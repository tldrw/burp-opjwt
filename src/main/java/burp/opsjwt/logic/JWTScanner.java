package burp.opsjwt.logic;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.scanner.audit.issues.AuditIssueSeverity;
import burp.opsjwt.model.JWTIssue;
import burp.opsjwt.model.JWTRecord;
import burp.opsjwt.model.JWTTableModel;
import burp.opsjwt.utils.ConfigManager;
import burp.opsjwt.model.Config;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import java.util.Base64;

public class JWTScanner {
    private final MontoyaApi api;
    private final JWTTableModel tableModel;
    private final Set<String> processedTokens = ConcurrentHashMap.newKeySet();
    private final ExecutorService executor = Executors.newFixedThreadPool(10);
    private final Config config;
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    private static final Pattern JWT_PATTERN = Pattern.compile("eyJ[A-Za-z0-9-_=]+\\.[A-Za-z0-9-_=]+\\.[A-Za-z0-9-_=]*");

    public JWTScanner(MontoyaApi api, JWTTableModel tableModel, Config config) {
        this.api = api;
        this.tableModel = tableModel;
        this.config = config;
    }

    public void scan(HttpRequestResponse httpRequestResponse) {
        HttpRequest request = httpRequestResponse.request();
        HttpResponse response = httpRequestResponse.response();
        String host = request.httpService().host();
        scanContent(httpRequestResponse, host, request.toString());
        if (response != null) {
            scanContent(httpRequestResponse, host, response.toString());
        }
    }

    private void scanContent(HttpRequestResponse httpRequestResponse, String host, String content) {
        Matcher matcher = JWT_PATTERN.matcher(content);
        while (matcher.find()) {
            String token = matcher.group();
            String key = host + ":" + token;
            if (processedTokens.add(key)) {
                processToken(httpRequestResponse, token);
            }
        }
    }

    private void processToken(HttpRequestResponse httpRequestResponse, String token) {
        String[] parts = token.split("\\.");
        if (parts.length < 3) return;

        try {
            String headerJson = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String alg = parseAlg(headerJson);
            
            JWTRecord record = new JWTRecord(idGenerator.getAndIncrement(), httpRequestResponse.request().url(), alg, token, httpRequestResponse);
            int rowIndex = tableModel.addRecord(record);

            executor.submit(() -> crack(record, rowIndex));
        } catch (Exception e) {
            // Error decoding
        }
    }

    private String parseAlg(String headerJson) {
        Pattern algPattern = Pattern.compile("\"alg\"\\s*:\\s*\"([^\"]+)\"");
        Matcher m = algPattern.matcher(headerJson);
        if (m.find()) {
            return m.group(1);
        }
        return "unknown";
    }

    private void crack(JWTRecord record, int rowIndex) {
        long startTime = System.currentTimeMillis();
        String alg = record.getAlg();
        String token = record.getToken();
        
        // 1. 破解开始日志
        api.logging().logToOutput(String.format("[*] Cracking ID: %d | Alg: %s | Token: %s", record.getId(), alg, token));

        if ("none".equalsIgnoreCase(alg)) {
            long timeTaken = System.currentTimeMillis() - startTime;
            record.setSecret("N/A");
            record.setSecretEncoded("UTF-8");
            record.setIssue("[+] Key found");
            tableModel.fireTableRowsUpdated(rowIndex, rowIndex);
            ConfigManager.logResult(config.getLogPath(), record.getUrl(), record.getToken(), "UTF-8", "N/A");
            
            api.logging().logToOutput(String.format("[+] Finished ID: %d | Time: %dms | Result: Key found | Mode: None | Secret: N/A", record.getId(), timeTaken));
            return;
        }

        String dictionaryPath = config.getDictionaryPath();
        if (dictionaryPath == null || dictionaryPath.isEmpty()) {
            long timeTaken = System.currentTimeMillis() - startTime;
            record.setIssue("No Dict");
            tableModel.fireTableRowsUpdated(rowIndex, rowIndex);
            api.logging().logToOutput(String.format("[-] Finished ID: %d | Time: %dms | Result: Not found", record.getId(), timeTaken));
            return;
        }

        String[] parts = token.split("\\.");
        if (parts.length < 3) {
            long timeTaken = System.currentTimeMillis() - startTime;
            api.logging().logToOutput(String.format("[-] Finished ID: %d | Time: %dms | Result: Not found", record.getId(), timeTaken));
            return;
        }
        
        String headerBase64 = parts[0];
        String payloadBase64 = parts[1];
        String signatureBase64 = parts[2];

        String bruteMode = config.getBruteMode();
        List<String> encodingsToTry = new ArrayList<>();
        if ("ALL".equalsIgnoreCase(bruteMode)) {
            encodingsToTry.addAll(Arrays.asList("UTF-8", "Base64 (Enc)", "Base64 (Dec)", "MD5"));
        } else {
            encodingsToTry.add(bruteMode);
        }

        try {
            String hmacAlg = JWTCracker.mapToHmac(alg);
            Mac mac = Mac.getInstance(hmacAlg);

            try (BufferedReader reader = new BufferedReader(new FileReader(dictionaryPath))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String secretCandidate = line.trim();
                    if (secretCandidate.isEmpty()) continue;

                    for (String encoding : encodingsToTry) {
                        byte[] secretBytes = JWTCracker.encodeSecret(secretCandidate, encoding);
                        if (secretBytes == null) continue; // 跳过无效的解码尝试

                        if (JWTCracker.verify(mac, hmacAlg, headerBase64, payloadBase64, signatureBase64, secretBytes)) {
                            long timeTaken = System.currentTimeMillis() - startTime;
                            
//                            // 专业性优化：如果是 Base64 解码模式且长度为 4n+1，记录截断后的标准形式
//                            String finalSecret = secretCandidate;
//                            if ("Base64 (Dec)".equals(encoding) && finalSecret.length() % 4 == 1) {
//                                finalSecret = finalSecret.substring(0, finalSecret.length() - 1);
//                            }
//
//                            record.setSecret(finalSecret);
                            record.setSecret(secretCandidate);
                            record.setSecretEncoded(encoding);
                            record.setIssue("[+] Key found");
                            tableModel.fireTableRowsUpdated(rowIndex, rowIndex);
                            ConfigManager.logResult(config.getLogPath(), record.getUrl(), record.getToken(), encoding, secretCandidate);
                            
                            // 2. 破解成功日志
                            api.logging().logToOutput(String.format("[+] Finished ID: %d | Time: %dms | Result: Key found | Mode: %s | Secret: %s",
                                record.getId(), timeTaken, encoding, secretCandidate));
                            return;
                        }
                    }
                }
            }
        } catch (Exception e) {
            api.logging().logToError("Error during cracking: " + e.getMessage());
        }

        // 3. 破解失败日志
        long timeTaken = System.currentTimeMillis() - startTime;
        api.logging().logToOutput(String.format("[-] Finished ID: %d | Time: %dms | Result: Not found", record.getId(), timeTaken));
        
        record.setIssue("Not found");
        tableModel.fireTableRowsUpdated(rowIndex, rowIndex);
    }
}

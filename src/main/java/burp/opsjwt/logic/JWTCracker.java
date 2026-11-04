package burp.opsjwt.logic;

import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class JWTCracker {

    /**
     * 验证 JWT 签名。
     * 对于 HS 算法，执行标准 HMAC 验证。
     * 对于 RS/ES/PS/EdDSA 算法，执行“算法混淆”验证（尝试将其作为 HMAC 处理）。
     */
    public static boolean verify(String alg, String headerBase64, String payloadBase64, String signatureBase64, byte[] secret) {
        try {
            String hmacAlg = mapToHmac(alg);
            if (hmacAlg == null) return false;

            Mac mac = Mac.getInstance(hmacAlg);
            return verify(mac, hmacAlg, headerBase64, payloadBase64, signatureBase64, secret);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean verify(Mac mac, String hmacAlg, String headerBase64, String payloadBase64, String signatureBase64, byte[] secret) {
        try {
            mac.init(new SecretKeySpec(secret, hmacAlg));
            byte[] signature = mac.doFinal((headerBase64 + "." + payloadBase64).getBytes(StandardCharsets.UTF_8));
            String calculatedSignature = Base64.getUrlEncoder().withoutPadding().encodeToString(signature);

            return calculatedSignature.equals(signatureBase64);
        } catch (Exception e) {
            return false;
        }
    }

    public static String mapToHmac(String alg) {
        String upperAlg = alg.toUpperCase();
        if (upperAlg.contains("256") || upperAlg.equals("EDDSA")) {
            return "HmacSHA256"; // EdDSA 和 256 系列默认尝试 HS256 混淆
        } else if (upperAlg.contains("384")) {
            return "HmacSHA384";
        } else if (upperAlg.contains("512")) {
            return "HmacSHA512";
        }
        return "HmacSHA256"; // 默认兜底
    }

    public static byte[] encodeSecret(String secret, String encoding) {
        try {
            String cleanSecret = secret.trim();
            switch (encoding) {
                case "Base64 (Enc)":
                    return Base64.getEncoder().encode(cleanSecret.getBytes(StandardCharsets.UTF_8));
                case "Base64 (Dec)":
                    // 容错处理：Base64 长度 4n+1 是非法的，且最后一位无法构成字节，手动截断以匹配宽松解码器行为
                    if (cleanSecret.length() % 4 == 1) {
                        cleanSecret = cleanSecret.substring(0, cleanSecret.length() - 1);
                    }
                    return Base64.getDecoder().decode(cleanSecret);
                case "MD5":
                    return md5(cleanSecret);
                case "UTF-8":
                    return cleanSecret.getBytes(StandardCharsets.UTF_8);
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static byte[] md5(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(hash).getBytes(StandardCharsets.UTF_8);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}

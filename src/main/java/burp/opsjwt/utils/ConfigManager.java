package burp.opsjwt.utils;

import burp.opsjwt.model.Config;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.constructor.Constructor;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.representer.Representer;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ConfigManager {
    private static final String CONFIG_DIR = System.getProperty("user.home") + File.separator + ".config" + File.separator + "opsjwt";
    private static final String CONFIG_FILE = CONFIG_DIR + File.separator + "config.yaml";

    public static Config loadConfig() {
        File file = new File(CONFIG_FILE);
        Config config;
        if (!file.exists()) {
            config = new Config();
        } else {
            try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                // 显式指定 Constructor 以确保正确映射到 Config 类
                Yaml yaml = new Yaml(new Constructor(Config.class, new LoaderOptions()));
                config = yaml.load(reader);
                if (config == null) {
                    config = new Config();
                }
            } catch (Exception e) {
                System.err.println("Failed to load config from " + CONFIG_FILE + ": " + e.getMessage());
                config = new Config();
            }
        }

        // 默认值补全
        if (config.getDictionaryPath() == null || config.getDictionaryPath().trim().isEmpty()) {
            config.setDictionaryPath(getExtensionDir() + File.separator + "jwt.txt");
        }
        if (config.getLogPath() == null || config.getLogPath().trim().isEmpty()) {
            config.setLogPath(getExtensionDir() + File.separator + "opsjwt_log.yaml");
        }

        return config;
    }

    public static String getExtensionDir() {
        return CONFIG_DIR;
    }

    public static void extractDefaultDictionary() {
        String extDir = getExtensionDir();
        try {
            Path dirPath = Paths.get(extDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
        } catch (IOException e) {
            System.err.println("Failed to create configuration directory: " + e.getMessage());
        }
        File targetFile = new File(extDir, "jwt.txt");
        if (!targetFile.exists()) {
            try (InputStream in = ConfigManager.class.getResourceAsStream("/jwt.txt")) {
                if (in == null) {
                    System.err.println("Default dictionary resource '/jwt.txt' not found in jar.");
                    writeFallbackDictionary(targetFile);
                    return;
                }
                Files.copy(in, targetFile.toPath());
                System.out.println("Extracted default dictionary to: " + targetFile.getAbsolutePath());
            } catch (Exception e) {
                System.err.println("Failed to extract default dictionary: " + e.getMessage());
                writeFallbackDictionary(targetFile);
            }
        }
    }

    private static void writeFallbackDictionary(File targetFile) {
        String fallbackData = "123456\nsecret\nadmin\npassword\njwt\nkey\n12345678\n";
        try {
            Files.write(targetFile.toPath(), fallbackData.getBytes(StandardCharsets.UTF_8));
            System.out.println("Created fallback dictionary at: " + targetFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to write fallback dictionary: " + e.getMessage());
        }
    }

    public static boolean saveConfig(Config config) {
        try {
            Path dirPath = Paths.get(CONFIG_DIR);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            DumperOptions options = new DumperOptions();
            options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
            
            // 使用 Representer 移除 YAML 中的 !!burp.opsjwt.model.Config 标签
            Representer representer = new Representer(options);
            representer.addClassTag(Config.class, Tag.MAP);
            
            Yaml yaml = new Yaml(new Constructor(Config.class, new LoaderOptions()), representer, options);
            try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(CONFIG_FILE), StandardCharsets.UTF_8)) {
                yaml.dump(config, writer);
                return true;
            }
        } catch (IOException e) {
            System.err.println("Failed to save config to " + CONFIG_FILE + ": " + e.getMessage());
            return false;
        }
    }

    public static int countDictionaryLines(String path) {
        if (path == null || path.isEmpty()) return 0;
        File file = new File(path);
        if (!file.exists() || !file.isFile()) return 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            int count = 0;
            while (reader.readLine() != null) count++;
            return count;
        } catch (IOException e) {
            return 0;
        }
    }

    public static void logResult(String logPath, String url, String token, String secretEncoded, String secret) {
        if (logPath == null || logPath.isEmpty()) return;
        try (FileWriter writer = new FileWriter(logPath, true)) {
            writer.write("- url: " + url + "\n");
            writer.write("  token: " + token + "\n");
            writer.write("  secret_encoded: " + (secretEncoded != null ? secretEncoded : "") + "\n");
            writer.write("  secret: " + (secret != null ? secret : "") + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

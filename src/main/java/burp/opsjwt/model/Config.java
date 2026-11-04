package burp.opsjwt.model;

import burp.opsjwt.utils.ConfigManager;
import java.io.File;

public class Config {
    private String bruteMode = "ALL";
    private String dictionaryPath = "";
    private String logPath = "";

    public Config() {
        String extDir = ConfigManager.getExtensionDir();
        this.dictionaryPath = extDir + File.separator + "jwt.txt";
        this.logPath = extDir + File.separator + "opsjwt_log.yaml";
    }


    public String getBruteMode() { return bruteMode; }
    public void setBruteMode(String bruteMode) { this.bruteMode = bruteMode; }
    public String getDictionaryPath() { return dictionaryPath; }
    public void setDictionaryPath(String dictionaryPath) { this.dictionaryPath = dictionaryPath; }
    public String getLogPath() { return logPath; }
    public void setLogPath(String logPath) { this.logPath = logPath; }
}

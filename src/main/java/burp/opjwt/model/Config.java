package burp.opjwt.model;

public class Config {
    private String bruteMode = "ALL";
    private String dictionaryPath = "";
    private String logPath = "";

    public String getBruteMode() { return bruteMode; }
    public void setBruteMode(String bruteMode) { this.bruteMode = bruteMode; }
    public String getDictionaryPath() { return dictionaryPath; }
    public void setDictionaryPath(String dictionaryPath) { this.dictionaryPath = dictionaryPath; }
    public String getLogPath() { return logPath; }
    public void setLogPath(String logPath) { this.logPath = logPath; }
}

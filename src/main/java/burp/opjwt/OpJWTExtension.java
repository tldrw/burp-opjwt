package burp.opjwt;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.handler.HttpHandler;
import burp.api.montoya.http.handler.HttpRequestToBeSent;
import burp.api.montoya.http.handler.HttpResponseReceived;
import burp.api.montoya.http.handler.RequestToBeSentAction;
import burp.api.montoya.http.handler.ResponseReceivedAction;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.opjwt.logic.JWTScanner;
import burp.opjwt.model.Config;
import burp.opjwt.model.JWTTableModel;
import burp.opjwt.ui.ConfigPanel;
import burp.opjwt.ui.DashboardPanel;
import burp.opjwt.ui.DecodePanel;
import burp.opjwt.utils.ConfigManager;

import javax.swing.*;

public class OpJWTExtension implements BurpExtension {
    private MontoyaApi api;
    private JWTScanner scanner;
    private JWTTableModel tableModel;
    private Config config;

    @Override
    public void initialize(MontoyaApi api) {
        this.api = api;
        api.extension().setName("OpJWT");

        ConfigManager.extractDefaultDictionary();
        this.config = ConfigManager.loadConfig();
        api.logging().logToOutput("Configuration loaded. Dictionary: " + config.getDictionaryPath());
        
        int keyCount = ConfigManager.countDictionaryLines(config.getDictionaryPath());
        api.logging().logToOutput("Load secret keys count: " + keyCount + ".");
        
        this.tableModel = new JWTTableModel();
        this.scanner = new JWTScanner(api, tableModel, config);

        JTabbedPane mainTab = new JTabbedPane();
        DecodePanel decodePanel = new DecodePanel();
        mainTab.addTab("DashBoard", new DashboardPanel(api, tableModel, decodePanel, mainTab));
        mainTab.addTab("Decode", decodePanel);
        mainTab.addTab("Config", new ConfigPanel(config));

        api.userInterface().registerSuiteTab("OpJWT", mainTab);

        api.http().registerHttpHandler(new HttpHandler() {
            @Override
            public RequestToBeSentAction handleHttpRequestToBeSent(HttpRequestToBeSent httpRequestToBeSent) {
                return RequestToBeSentAction.continueWith(httpRequestToBeSent);
            }

            @Override
            public ResponseReceivedAction handleHttpResponseReceived(HttpResponseReceived httpResponseReceived) {
                scanner.scan(HttpRequestResponse.httpRequestResponse(httpResponseReceived.initiatingRequest(), httpResponseReceived));
                return ResponseReceivedAction.continueWith(httpResponseReceived);
            }
        });

        api.logging().logToOutput("OpJWT loaded successfully.");
    }
}

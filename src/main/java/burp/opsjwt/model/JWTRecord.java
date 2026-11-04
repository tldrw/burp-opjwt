package burp.opsjwt.model;

import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;

public class JWTRecord {
    private final int id;
    private final String url;
    private final String alg;
    private String secret;
    private String secretEncoded;
    private String issue;
    private final HttpRequest request;
    private final HttpResponse response;
    private final HttpRequestResponse requestResponse;
    private final String token;

    public JWTRecord(int id, String url, String alg, String token, HttpRequestResponse requestResponse) {
        this.id = id;
        this.url = url;
        this.alg = alg;
        this.token = token;
        this.request = requestResponse.request();
        this.response = requestResponse.response();
        this.requestResponse = requestResponse;
        this.issue = "Cracking...";
        this.secret = "";
        this.secretEncoded = "";
    }

    public int getId() { return id; }
    public String getUrl() { return url; }
    public String getAlg() { return alg; }
    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }
    public String getSecretEncoded() { return secretEncoded; }
    public void setSecretEncoded(String secretEncoded) { this.secretEncoded = secretEncoded; }
    public String getIssue() { return issue; }
    public void setIssue(String issue) { this.issue = issue; }
    public HttpRequest getRequest() { return request; }
    public HttpResponse getResponse() { return response; }
    public HttpRequestResponse getRequestResponse() { return requestResponse; }
    public String getToken() { return token; }
}

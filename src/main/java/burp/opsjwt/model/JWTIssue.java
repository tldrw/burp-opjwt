package burp.opsjwt.model;

import burp.api.montoya.collaborator.Interaction;
import burp.api.montoya.http.HttpService;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.scanner.audit.issues.AuditIssue;
import burp.api.montoya.scanner.audit.issues.AuditIssueConfidence;
import burp.api.montoya.scanner.audit.issues.AuditIssueDefinition;
import burp.api.montoya.scanner.audit.issues.AuditIssueSeverity;

import java.util.Arrays;
import java.util.List;

public class JWTIssue implements AuditIssue {
    private final String name;
    private final String detail;
    private final AuditIssueSeverity severity;
    private final HttpRequestResponse requestResponse;

    public JWTIssue(String name, String detail, AuditIssueSeverity severity, HttpRequestResponse requestResponse) {
        this.name = name;
        this.detail = detail;
        this.severity = severity;
        this.requestResponse = requestResponse;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String detail() {
        return detail;
    }

    @Override
    public String remediation() {
        return null;
    }

    @Override
    public HttpService httpService() {
        return requestResponse.httpService();
    }

    @Override
    public String baseUrl() {
        return requestResponse.request().url();
    }

    @Override
    public AuditIssueSeverity severity() {
        return severity;
    }

    @Override
    public AuditIssueConfidence confidence() {
        return AuditIssueConfidence.CERTAIN;
    }

    @Override
    public List<HttpRequestResponse> requestResponses() {
        return Arrays.asList(requestResponse);
    }

    @Override
    public List<Interaction> collaboratorInteractions() {
        return List.of();
    }

    @Override
    public AuditIssueDefinition definition() {
        return null;
    }
}

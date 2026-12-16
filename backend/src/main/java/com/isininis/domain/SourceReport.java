package com.isininis.domain;

public class SourceReport {
    private Enums.JobSource source;
    private String status;
    private int fetched;
    private int matched;
    private String message;

    public SourceReport() {}

    public SourceReport(Enums.JobSource source, String status, int fetched, int matched, String message) {
        this.source = source;
        this.status = status;
        this.fetched = fetched;
        this.matched = matched;
        this.message = message;
    }

    public Enums.JobSource getSource() { return source; }
    public void setSource(Enums.JobSource source) { this.source = source; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getFetched() { return fetched; }
    public void setFetched(int fetched) { this.fetched = fetched; }
    public int getMatched() { return matched; }
    public void setMatched(int matched) { this.matched = matched; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}

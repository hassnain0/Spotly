package com.example.spotmateAdmin.models;

public class Report {
    private String reportId;
    private String spotName;
    private String lotName;
    private String description;
    private long timestamp;
    private String adminId;

    public Report() {}

    public Report(String reportId, String spotName, String lotName, String description, long timestamp, String adminId) {
        this.reportId = reportId;
        this.spotName = spotName;
        this.lotName = lotName;
        this.description = description;
        this.timestamp = timestamp;
        this.adminId = adminId;
    }

    // Getter and Setter for reportId
    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    // Getter and Setter for spotName
    public String getSpotName() {
        return spotName;
    }

    public void setSpotName(String spotName) {
        this.spotName = spotName;
    }

    // Getter and Setter for lotName
    public String getLotName() {
        return lotName;
    }

    public void setLotName(String lotName) {
        this.lotName = lotName;
    }

    // Getter and Setter for description
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Getter and Setter for timestamp
    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    // Getter and Setter for adminId
    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }
}

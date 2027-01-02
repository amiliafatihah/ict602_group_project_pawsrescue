package com.example.pawsrescue;

// JSON payload sent to api.php to insert into pet_reports
public class ReportRequest {
    private final String username;
    private final String category;
    private final String description;
    private final double latitude;
    private final double longitude;
    private final String user_agent;

    public ReportRequest(String username, String category, String description,
                         double latitude, double longitude, String user_agent) {
        this.username = username;
        this.category = category;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.user_agent = user_agent;
    }
}
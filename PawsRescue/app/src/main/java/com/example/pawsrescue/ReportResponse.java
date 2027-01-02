package com.example.pawsrescue;

// Response returned by api.php on HTTP 201
public class ReportResponse {
    private String status;
    private int id;
    private String error;

    public String getStatus() { return status; }
    public int getId() { return id; }
    public String getError() { return error; }
}
package com.example.pawsrescue;

// JSON response model returned by login.php and register.php
public class AuthResponse {
    private boolean ok;
    private int user_id;
    private String username;
    private String error;

    public boolean isOk() { return ok; }
    public int getUserId() { return user_id; }
    public String getUsername() { return username; }
    public String getError() { return error; }
}
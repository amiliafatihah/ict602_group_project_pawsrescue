package com.example.pawsrescue;

// JSON request body sent to login.php and register.php
public class AuthRequest {
    private final String username;
    private final String password;

    public AuthRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
package com.example.organizakids.net.dto;

public class AuthLoginRequest {
    public String email;
    public String password;
    public AuthLoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }
}
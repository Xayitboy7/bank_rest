package com.example.bankcards.dto;

public class AuthResponse {

    private String token;

    // Конструкторы
    public AuthResponse() {}

    public AuthResponse(String token) {
        this.token = token;
    }

    // Геттер и сеттер
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}

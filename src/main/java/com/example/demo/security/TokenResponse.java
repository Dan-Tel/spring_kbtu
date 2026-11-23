package com.example.demo.security;

public record TokenResponse(
        String token,
        long expiresIn
) {}

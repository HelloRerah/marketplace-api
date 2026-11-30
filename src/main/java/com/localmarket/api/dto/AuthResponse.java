package com.localmarket.api.dto;

public record AuthResponse(String token, String tokenType, long expiresIn, UserResponse user) {
}
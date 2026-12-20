package com.example.todo_management.dto.response.auth;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}

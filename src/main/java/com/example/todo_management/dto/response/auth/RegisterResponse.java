package com.example.todo_management.dto.response.auth;

import java.time.Instant;
import java.util.UUID;

public record RegisterResponse(
        UUID id,
        String name,
        String email,
        String role,
        boolean isActive,
        Instant createdAt
) {
}

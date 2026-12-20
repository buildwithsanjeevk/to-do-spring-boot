package com.example.todo_management.dto.request.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "name is required")
        @Size(max=100, message = "name must be at most 100 characters")
        String name,

        @NotBlank(message = "email is required")
        @Size(max=100, message = "email must be at most 100 characters")
        String email,

        @NotBlank(message = "password is required")
        @Size(min=6, max=50, message = "password must be between 6 and 50 characters")
        String password
) {
}

package com.example.todo_management.dto.request.category;

import jakarta.validation.constraints.NotNull;

public record UpdateCategoryStatusRequest(
        @NotNull(message = "Active status is required")
        Boolean active
) {
}

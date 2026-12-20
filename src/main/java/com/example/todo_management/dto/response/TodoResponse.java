package com.example.todo_management.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TodoResponse(
        UUID id,
        String title,
        String description,
        String status,
        String priority,
        LocalDate dueDate,
        UUID categoryId,
        Instant createdAt,
        Instant updatedAt
) {
}

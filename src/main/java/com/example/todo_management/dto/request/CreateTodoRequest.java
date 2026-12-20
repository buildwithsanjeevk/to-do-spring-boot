package com.example.todo_management.dto.request;

import com.example.todo_management.entity.TodoPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record CreateTodoRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 100, message = "Title must not exceed 100 characters")
        String title,

        String description,
        @NotNull(message = "Category ID is required")
        UUID categoryId,

        @NotNull(message = "Priority is required")
        TodoPriority priority,

        LocalDate dueDate
) {
}

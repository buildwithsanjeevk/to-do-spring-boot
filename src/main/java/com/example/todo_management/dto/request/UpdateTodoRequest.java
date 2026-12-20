package com.example.todo_management.dto.request;

import com.example.todo_management.entity.TodoPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateTodoRequest(
        @NotBlank(message = "Title cannot be blank")
        @Size(max = 100, message = "Title cannot exceed 100 characters")
        String title,

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description,
        @NotNull(message = "Category ID cannot be null")
        String categoryId,

        @NotNull(message = "Priority cannot be null")
        TodoPriority priority,

        LocalDate dueDate
) {
}

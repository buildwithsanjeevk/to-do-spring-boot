package com.example.todo_management.dto.request;

import com.example.todo_management.entity.TodoStatus;
import jakarta.validation.constraints.NotNull;


public record UpdateTodoStatusRequest(
        @NotNull(message = "Status is required")
        TodoStatus status
) {
}

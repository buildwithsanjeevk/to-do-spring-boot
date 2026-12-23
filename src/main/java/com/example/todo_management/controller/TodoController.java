package com.example.todo_management.controller;

import com.example.todo_management.dto.request.CreateTodoRequest;
import com.example.todo_management.dto.request.UpdateTodoRequest;
import com.example.todo_management.dto.request.UpdateTodoStatusRequest;
import com.example.todo_management.dto.response.TodoResponse;
import com.example.todo_management.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/todos")
public class TodoController {
    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @PostMapping
    public ResponseEntity<TodoResponse> createTodo(@Valid @RequestBody CreateTodoRequest request, Authentication authentication) {
        TodoResponse response = todoService.createTodo(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<TodoResponse>> getAllTodos(
            Authentication authentication,
            @RequestParam(required = false, defaultValue = "") String search,
            Pageable pageable
    ) {

        Page<TodoResponse> todos =
                todoService.getAllTodos(authentication.getName(), search, pageable);

        return ResponseEntity.ok(todos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getTodoById(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        TodoResponse response = todoService.getTodoById(
                id,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> updateTodo(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTodoRequest request,
            Authentication authentication
    ) {
        TodoResponse response = todoService.updateTodo(
                id,
                request,
                authentication.getName()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        todoService.deleteTodo(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TodoResponse> updateTodoStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTodoStatusRequest request,
            Authentication authentication
    ) {
        TodoResponse response = todoService.updateTodoStatus(
                id,
                request,
                authentication.getName()
        );
        return ResponseEntity.ok(response);
    }
}

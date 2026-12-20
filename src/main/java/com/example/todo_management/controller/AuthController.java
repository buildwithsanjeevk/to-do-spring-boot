package com.example.todo_management.controller;

import com.example.todo_management.dto.request.auth.LoginRequest;
import com.example.todo_management.dto.request.auth.RegisterRequest;
import com.example.todo_management.dto.response.auth.AuthResponse;
import com.example.todo_management.dto.response.auth.RegisterResponse;
import com.example.todo_management.service.AuthService;
import com.example.todo_management.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<RegisterResponse> getCurrentUser(
            Authentication authentication
    ) {
        String email = authentication.getName();
        RegisterResponse response = authService.getCurrentUser(email);
        return ResponseEntity.ok(response);
    }
}

package com.example.todo_management.service;

import com.example.todo_management.dto.request.auth.LoginRequest;
import com.example.todo_management.dto.response.auth.AuthResponse;
import com.example.todo_management.dto.response.auth.RegisterResponse;
import com.example.todo_management.entity.User;
import com.example.todo_management.exception.ResourceNotFoundException;
import com.example.todo_management.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if(!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        if(!user.isActive()) {
            throw new BadCredentialsException("User is not active");
        }
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return new AuthResponse(token, "Bearer", 3600);
    }

    @Transactional(readOnly = true)
    public RegisterResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return new RegisterResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().name(), user.isActive(), user.getCreatedAt());
    }
}

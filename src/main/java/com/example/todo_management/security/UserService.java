package com.example.todo_management.security;

import com.example.todo_management.dto.request.auth.RegisterRequest;
import com.example.todo_management.dto.response.auth.RegisterResponse;
import com.example.todo_management.entity.User;
import com.example.todo_management.exception.DuplicateResourceException;
import com.example.todo_management.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = request.email();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("User with email " + email + " already exists");
        }
        String encodedPassword = passwordEncoder.encode(request.password());
        User user = new User(request.name(), email, encodedPassword);

        User savedUser = userRepository.save(user);
        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                savedUser.isActive(),
                savedUser.getCreatedAt()
        );
    }
}

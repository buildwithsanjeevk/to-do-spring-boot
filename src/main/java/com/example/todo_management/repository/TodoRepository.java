package com.example.todo_management.repository;

import com.example.todo_management.entity.Todo;
import com.example.todo_management.entity.TodoStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TodoRepository extends JpaRepository<Todo, UUID> {
    List<Todo> findByUserIdAndDeletedFalse(UUID userId);

    Optional<Todo> findByIdAndUserIdAndDeletedFalse(UUID id, UUID userId);


    List<Todo> findByUserIdAndStatus(UUID userId, String status);

    List<Todo> findByUserIdAndPriority(UUID userId, String priority);

    List<Todo> findByUserIdAndCategoryId(UUID userId, UUID categoryId);

    Page<Todo> findByUserIdAndDeletedFalse(UUID userId, Pageable pageable);

    Page<Todo> findByUserIdAndDeletedFalseAndTitleContainingIgnoreCase(
            UUID userId,
            String title,
            Pageable pageable
    );
    // Paginated filtering by status
    Page<Todo> findByUserIdAndStatusAndDeletedFalse(
            UUID userId,
            TodoStatus status,
            Pageable pageable
    );



    // Count todos by user and status
    long countByUserIdAndStatusAndDeletedFalse(
            UUID userId,
            TodoStatus status
    );
}

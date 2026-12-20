package com.example.todo_management.repository;

import com.example.todo_management.entity.TodoCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TodoCategoryRepository extends JpaRepository<TodoCategory, UUID> {

    Optional<TodoCategory> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<TodoCategory> findByActiveTrue();

    List<TodoCategory> findByActive(boolean active);
}

package com.example.todo_management.service;

import com.example.todo_management.dto.request.CreateTodoRequest;
import com.example.todo_management.dto.request.UpdateTodoRequest;
import com.example.todo_management.dto.request.UpdateTodoStatusRequest;
import com.example.todo_management.dto.request.category.CreateCategoryRequest;
import com.example.todo_management.dto.response.TodoResponse;
import com.example.todo_management.entity.*;
import com.example.todo_management.exception.ResourceNotFoundException;
import com.example.todo_management.repository.TodoCategoryRepository;
import com.example.todo_management.repository.TodoRepository;
import com.example.todo_management.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TodoService {
    private final TodoRepository todoRepository;
    private  final UserRepository userRepository;
    private final TodoCategoryRepository categoryRepository;

    public TodoService(TodoRepository todoRepository, UserRepository userRepository, TodoCategoryRepository categoryRepository) {
        this.todoRepository = todoRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public TodoResponse createTodo(
            CreateTodoRequest request,
            String email
    ) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if(!user.isActive()) {
            throw  new IllegalStateException("User is not active");
        }

        TodoCategory todoCategory = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        if(!todoCategory.isActive()) {
            throw new IllegalStateException("Category is not active");
        }

        Todo todo  = new Todo();
        todo.setUser(user);
        todo.setCategory(todoCategory);
        todo.setTitle(request.title().trim());
        todo.setDescription(request.description().trim());
        todo.setPriority(request.priority());
        todo.setStatus(TodoStatus.PENDING); // Assuming default status is PENDING
        todo.setDueDate(request.dueDate());

        Todo savedTodo = todoRepository.save(todo);

        return mapToResponse(savedTodo);
    }

    @Transactional(readOnly = true)
    public Page<TodoResponse> getAllTodos(
            String email,
            String search,
            Pageable pageable
    ) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        Page<Todo> todos;

        if (search == null || search.isBlank()) {
            todos = todoRepository.findByUserIdAndDeletedFalse(
                    user.getId(),
                    pageable
            );
        } else {
            todos = todoRepository
                    .findByUserIdAndDeletedFalseAndTitleContainingIgnoreCase(
                            user.getId(),
                            search.trim(),
                            pageable
                    );
        }

        return todos.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public TodoResponse getTodoById(UUID id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Todo todo = todoRepository.findByIdAndUserIdAndDeletedFalse( id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found"));
        return mapToResponse(todo);
    }

    @Transactional
    public TodoResponse updateTodo(UUID id, UpdateTodoRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Todo todo = todoRepository.findByIdAndUserIdAndDeletedFalse(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found"));

        // Update fields
        todo.setTitle(request.title().trim());
        todo.setDescription(request.description().trim());
        todo.setPriority(request.priority());
        todo.setDueDate(request.dueDate());

        // If category is being updated, fetch and set the new category
        if (!todo.getCategory().getId().equals(UUID.fromString(request.categoryId()))) {
            TodoCategory newCategory = categoryRepository.findById(UUID.fromString(request.categoryId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            if(!newCategory.isActive()) {
                throw new IllegalStateException("Category is not active");
            }
            todo.setCategory(newCategory);
        }

        Todo updatedTodo = todoRepository.save(todo);
        return mapToResponse(updatedTodo);
    }


    private TodoResponse mapToResponse(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.getStatus().name(),
                todo.getPriority().name(),
                todo.getDueDate(),
                todo.getCategory().getId(),
                todo.getCreatedAt(),
                todo.getUpdatedAt()
        );
    }

    @Transactional
    public void deleteTodo(UUID id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Todo todo = todoRepository.findByIdAndUserIdAndDeletedFalse(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found"));

        if(user.getRole().equals(UserRole.USER) && !todo.getUser().getId().equals(user.getId())) {
            throw new IllegalStateException("User is not the owner of this todo");
        }
        // Soft delete by setting the deleted flag to true
        todo.setDeleted(true);
        todoRepository.save(todo);
    }

    @Transactional
    public TodoResponse updateTodoStatus(UUID id, UpdateTodoStatusRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Todo todo = todoRepository.findByIdAndUserIdAndDeletedFalse(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found"));

        // Update status
        todo.setStatus(request.status());

        Todo updatedTodo = todoRepository.save(todo);
        return mapToResponse(updatedTodo);
    }
}

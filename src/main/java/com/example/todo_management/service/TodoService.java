package com.example.todo_management.service;

import com.example.todo_management.dto.request.CreateTodoRequest;
import com.example.todo_management.dto.request.category.CreateCategoryRequest;
import com.example.todo_management.dto.response.TodoResponse;
import com.example.todo_management.entity.*;
import com.example.todo_management.repository.TodoCategoryRepository;
import com.example.todo_management.repository.TodoRepository;
import com.example.todo_management.repository.UserRepository;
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
                .orElseThrow(() -> new RuntimeException("User not found"));

        if(!user.isActive()) {
            throw  new IllegalStateException("User is not active");
        }

        TodoCategory todoCategory = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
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
    public List<TodoResponse> getAllTodos(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return todoRepository.findByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TodoResponse getTodoById(UUID id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Todo todo = todoRepository.findByIdAndUserId( id, user.getId())
                .orElseThrow(() -> new RuntimeException("Todo not found"));
        return mapToResponse(todo);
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
}

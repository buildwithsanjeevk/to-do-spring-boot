package com.example.todo_management.service;

import com.example.todo_management.dto.request.category.CreateCategoryRequest;
import com.example.todo_management.dto.request.category.UpdateCategoryRequest;
import com.example.todo_management.dto.request.category.UpdateCategoryStatusRequest;
import com.example.todo_management.dto.response.category.CategoryResponse;
import com.example.todo_management.entity.TodoCategory;
import com.example.todo_management.exception.DuplicateResourceException;
import com.example.todo_management.exception.ResourceNotFoundException;
import com.example.todo_management.repository.TodoCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CategoryService {
    private final TodoCategoryRepository categoryRepository;

    public CategoryService(TodoCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public CategoryResponse create(CreateCategoryRequest request) {
        String name = request.name().trim();
        if(categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException(
                    "Category already exists: " + name
            );
        }

        TodoCategory category = new TodoCategory(
                name,
                request.description()
        );
        TodoCategory savedCategory = categoryRepository.save(category);
        return toResponse(savedCategory);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllActive() {
        return  categoryRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(UUID id) {
        TodoCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return toResponse(category);
    }

    @Transactional
    public CategoryResponse update(UUID id, UpdateCategoryRequest request) {
        TodoCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        String name = request.name().trim();
        if(!category.getName().equalsIgnoreCase(name) && categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException(
                    "Category already exists: " + name
            );
        }

        category.setName(name);
        category.setDescription(request.description());
        TodoCategory updatedCategory = categoryRepository.save(category);
        return toResponse(updatedCategory);
    }

    @Transactional
    public CategoryResponse updateStatus(UUID id, UpdateCategoryStatusRequest request) {
        TodoCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        category.setActive(request.active());
        TodoCategory updatedCategory = categoryRepository.save(category);
        return toResponse(updatedCategory);
    }

    @Transactional
    public void deactivateCategory(UUID id) {
        TodoCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        category.setActive(false);
        categoryRepository.save(category);
    }

    private CategoryResponse toResponse(TodoCategory category) {

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}

package com.todo.service;

import com.todo.dto.CategoryDtos.*;
import com.todo.dto.Mappers;
import com.todo.entity.Category;
import com.todo.exception.ConflictException;
import com.todo.exception.ResourceNotFoundException;
import com.todo.repository.CategoryRepository;
import com.todo.repository.TaskRepository;
import com.todo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public CategoryService(CategoryRepository categoryRepository, TaskRepository taskRepository,
                           UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list(Long userId) {
        return categoryRepository.findByUserIdOrderByNameAsc(userId).stream()
                .map(c -> Mappers.toCategory(c, taskRepository.countByCategoryId(c.getId())))
                .toList();
    }

    @Transactional
    public CategoryResponse create(Long userId, CategoryRequest req) {
        String name = req.name().trim();
        if (categoryRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new ConflictException("Category \"" + name + "\" already exists");
        }
        Category c = categoryRepository.save(Category.builder()
                .name(name).color(req.color()).user(userRepository.getReferenceById(userId)).build());
        return Mappers.toCategory(c, 0L);
    }

    @Transactional
    public CategoryResponse update(Long userId, Long id, CategoryRequest req) {
        Category c = find(userId, id);
        String name = req.name().trim();
        if (!c.getName().equalsIgnoreCase(name) && categoryRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new ConflictException("Category \"" + name + "\" already exists");
        }
        c.setName(name);
        c.setColor(req.color());
        return Mappers.toCategory(c, taskRepository.countByCategoryId(id));
    }

    /** Tasks in the category are kept and become uncategorized. */
    @Transactional
    public void delete(Long userId, Long id) {
        Category c = find(userId, id);
        taskRepository.clearCategory(id);
        categoryRepository.delete(c);
    }

    private Category find(Long userId, Long id) {
        return categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }
}

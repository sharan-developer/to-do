package com.todo.controller;

import com.todo.dto.CategoryDtos.*;
import com.todo.security.AuthUser;
import com.todo.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) { this.categoryService = categoryService; }

    @GetMapping
    public List<CategoryResponse> list(@AuthenticationPrincipal AuthUser me) { return categoryService.list(me.getId()); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody CategoryRequest req) {
        return categoryService.create(me.getId(), req);
    }

    @PutMapping("/{id}")
    public CategoryResponse update(@AuthenticationPrincipal AuthUser me, @PathVariable Long id,
                                   @Valid @RequestBody CategoryRequest req) {
        return categoryService.update(me.getId(), id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        categoryService.delete(me.getId(), id);
    }
}

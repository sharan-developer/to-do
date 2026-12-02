package com.todo.dto;

import jakarta.validation.constraints.*;

public final class CategoryDtos {
    private CategoryDtos() {}

    public record CategoryRequest(
            @NotBlank @Size(max = 50) String name,
            @NotBlank @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "must be a hex color like #6366f1") String color) {}

    /** taskCount is only populated by the categories list endpoint. */
    public record CategoryResponse(Long id, String name, String color, Long taskCount) {}
}

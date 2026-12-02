package com.todo.dto;

import com.todo.entity.Priority;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class TaskDtos {
    private TaskDtos() {}

    public record TaskRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 2000) String description,
            Priority priority,
            LocalDate dueDate,
            LocalDateTime reminderAt,
            Boolean important,
            Long categoryId,
            @Size(max = 10) List<@NotBlank @Size(max = 30) String> tags) {}

    public record TaskResponse(
            Long id, String title, String description, boolean completed, boolean important,
            Priority priority, LocalDate dueDate, LocalDateTime reminderAt, LocalDateTime completedAt,
            LocalDateTime createdAt, LocalDateTime updatedAt,
            CategoryDtos.CategoryResponse category, List<TagResponse> tags) {}

    public record TagResponse(Long id, String name) {}

    /** Query filters for listing tasks. */
    public record TaskFilter(
            String view, String search, Priority priority, Long categoryId, Long tagId,
            LocalDate dueFrom, LocalDate dueTo, String sortBy, String direction, LocalDate today) {}

    public record DayStat(LocalDate date, long created, long completed) {}

    public record StatsResponse(
            long total, long completed, long pending, long overdue, long dueToday, double completionRate,
            List<DayStat> daily, List<TaskResponse> recentTasks, List<TaskResponse> dueTodayTasks) {}
}

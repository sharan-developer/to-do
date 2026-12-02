package com.todo.controller;

import com.todo.dto.TaskDtos.*;
import com.todo.entity.Priority;
import com.todo.security.AuthUser;
import com.todo.service.StatsService;
import com.todo.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TaskController {
    private final TaskService taskService;
    private final StatsService statsService;

    public TaskController(TaskService taskService, StatsService statsService) {
        this.taskService = taskService;
        this.statsService = statsService;
    }

    /** view: all | today | upcoming | completed | important | overdue | pending */
    @GetMapping("/tasks")
    public List<TaskResponse> list(
            @AuthenticationPrincipal AuthUser me,
            @RequestParam(required = false) String view,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long tagId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueTo,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate today) {
        return taskService.list(me.getId(), new TaskFilter(view, search, priority, categoryId, tagId,
                dueFrom, dueTo, sortBy, direction, today));
    }

    @GetMapping("/tasks/{id}")
    public TaskResponse get(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return taskService.get(me.getId(), id);
    }

    @PostMapping("/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody TaskRequest req) {
        return taskService.create(me.getId(), req);
    }

    @PutMapping("/tasks/{id}")
    public TaskResponse update(@AuthenticationPrincipal AuthUser me, @PathVariable Long id,
                               @Valid @RequestBody TaskRequest req) {
        return taskService.update(me.getId(), id, req);
    }

    @DeleteMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        taskService.delete(me.getId(), id);
    }

    @PatchMapping("/tasks/{id}/toggle-complete")
    public TaskResponse toggleComplete(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return taskService.toggleComplete(me.getId(), id);
    }

    @PatchMapping("/tasks/{id}/toggle-important")
    public TaskResponse toggleImportant(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return taskService.toggleImportant(me.getId(), id);
    }

    @GetMapping("/stats")
    public StatsResponse stats(
            @AuthenticationPrincipal AuthUser me,
            @RequestParam(defaultValue = "7") int days,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate today) {
        return statsService.stats(me.getId(), today, days);
    }
}

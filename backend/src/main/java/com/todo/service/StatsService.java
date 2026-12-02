package com.todo.service;

import com.todo.dto.Mappers;
import com.todo.dto.TaskDtos.*;
import com.todo.entity.Task;
import com.todo.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class StatsService {
    private final TaskRepository taskRepository;

    public StatsService(TaskRepository taskRepository) { this.taskRepository = taskRepository; }

    @Transactional(readOnly = true)
    public StatsResponse stats(Long userId, LocalDate today, int days) {
        if (today == null) today = LocalDate.now();
        days = Math.max(1, Math.min(days, 30));

        long total = taskRepository.countByUserId(userId);
        long completed = taskRepository.countByUserIdAndCompletedTrue(userId);
        long overdue = taskRepository.countByUserIdAndCompletedFalseAndDueDateBefore(userId, today);
        long dueToday = taskRepository.countByUserIdAndCompletedFalseAndDueDate(userId, today);
        double rate = total == 0 ? 0 : Math.round(completed * 1000.0 / total) / 10.0;

        LocalDate from = today.minusDays(days - 1L);
        Map<LocalDate, long[]> buckets = new TreeMap<>();
        for (int i = 0; i < days; i++) buckets.put(from.plusDays(i), new long[2]);

        for (Task t : taskRepository.findByUserIdAndCreatedAtGreaterThanEqual(userId, from.atStartOfDay())) {
            long[] b = buckets.get(t.getCreatedAt().toLocalDate());
            if (b != null) b[0]++;
        }
        for (Task t : taskRepository.findByUserIdAndCompletedAtGreaterThanEqual(userId, from.atStartOfDay())) {
            long[] b = buckets.get(t.getCompletedAt().toLocalDate());
            if (b != null) b[1]++;
        }
        List<DayStat> daily = buckets.entrySet().stream()
                .map(e -> new DayStat(e.getKey(), e.getValue()[0], e.getValue()[1])).toList();

        List<TaskResponse> recent = taskRepository.findTop5ByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(Mappers::toTask).toList();
        List<TaskResponse> dueTodayTasks = taskRepository.findByUserIdAndDueDate(userId, today).stream()
                .sorted(Comparator.comparing(Task::isCompleted).thenComparing(t -> t.getPriority().ordinal(), Comparator.reverseOrder()))
                .map(Mappers::toTask).toList();

        return new StatsResponse(total, completed, total - completed, overdue, dueToday, rate,
                daily, recent, dueTodayTasks);
    }
}

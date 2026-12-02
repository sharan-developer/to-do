package com.todo.service;

import com.todo.dto.Mappers;
import com.todo.dto.TaskDtos.*;
import com.todo.entity.*;
import com.todo.exception.ResourceNotFoundException;
import com.todo.repository.*;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class TaskService {
    private static final Set<String> SORTABLE = Set.of("createdAt", "dueDate", "priority", "title");

    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, CategoryRepository categoryRepository,
                       TagRepository tagRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> list(Long userId, TaskFilter f) {
        LocalDate today = f.today() != null ? f.today() : LocalDate.now();
        String view = f.view() == null ? "all" : f.view().toLowerCase();

        Specification<Task> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("user").get("id"), userId));

            switch (view) {
                case "today" -> ps.add(cb.equal(root.get("dueDate"), today));
                case "upcoming" -> {
                    ps.add(cb.greaterThan(root.get("dueDate"), today));
                    ps.add(cb.isFalse(root.get("completed")));
                }
                case "completed" -> ps.add(cb.isTrue(root.get("completed")));
                case "important" -> {
                    ps.add(cb.isTrue(root.get("important")));
                    ps.add(cb.isFalse(root.get("completed")));
                }
                case "overdue" -> {
                    ps.add(cb.lessThan(root.get("dueDate"), today));
                    ps.add(cb.isFalse(root.get("completed")));
                }
                case "pending" -> ps.add(cb.isFalse(root.get("completed")));
                default -> { /* "all" */ }
            }

            if (f.search() != null && !f.search().isBlank()) {
                String like = "%" + f.search().trim().toLowerCase() + "%";
                ps.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(cb.coalesce(root.<String>get("description"), "")), like)));
            }
            if (f.priority() != null) ps.add(cb.equal(root.get("priority"), f.priority()));
            if (f.categoryId() != null) ps.add(cb.equal(root.get("category").get("id"), f.categoryId()));
            if (f.dueFrom() != null) ps.add(cb.greaterThanOrEqualTo(root.get("dueDate"), f.dueFrom()));
            if (f.dueTo() != null) ps.add(cb.lessThanOrEqualTo(root.get("dueDate"), f.dueTo()));
            if (f.tagId() != null) {
                Join<Task, Tag> tags = root.join("tags");
                ps.add(cb.equal(tags.get("id"), f.tagId()));
                query.distinct(true);
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };

        String sortBy = SORTABLE.contains(f.sortBy()) ? f.sortBy() : "createdAt";
        Sort.Direction dir = "asc".equalsIgnoreCase(f.direction()) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(dir, sortBy).and(Sort.by(Sort.Direction.DESC, "id"));

        return taskRepository.findAll(spec, sort).stream().map(Mappers::toTask).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse get(Long userId, Long id) {
        return Mappers.toTask(find(userId, id));
    }

    @Transactional
    public TaskResponse create(Long userId, TaskRequest req) {
        Task task = Task.builder().user(userRepository.getReferenceById(userId)).build();
        apply(task, userId, req);
        return Mappers.toTask(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(Long userId, Long id, TaskRequest req) {
        Task task = find(userId, id);
        apply(task, userId, req);
        return Mappers.toTask(task);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        taskRepository.delete(find(userId, id));
    }

    @Transactional
    public TaskResponse toggleComplete(Long userId, Long id) {
        Task task = find(userId, id);
        boolean now = !task.isCompleted();
        task.setCompleted(now);
        task.setCompletedAt(now ? LocalDateTime.now() : null);
        return Mappers.toTask(task);
    }

    @Transactional
    public TaskResponse toggleImportant(Long userId, Long id) {
        Task task = find(userId, id);
        task.setImportant(!task.isImportant());
        return Mappers.toTask(task);
    }

    // ---- helpers ----
    private Task find(Long userId, Long id) {
        // Scoping by userId guarantees users can only reach their own tasks.
        return taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

    private void apply(Task task, Long userId, TaskRequest req) {
        task.setTitle(req.title().trim());
        task.setDescription(req.description() == null || req.description().isBlank() ? null : req.description().trim());
        task.setPriority(req.priority() == null ? Priority.MEDIUM : req.priority());
        task.setDueDate(req.dueDate());
        task.setReminderAt(req.reminderAt());
        task.setImportant(Boolean.TRUE.equals(req.important()));

        if (req.categoryId() == null) {
            task.setCategory(null);
        } else {
            task.setCategory(categoryRepository.findByIdAndUserId(req.categoryId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found")));
        }

        Set<Tag> tags = new LinkedHashSet<>();
        if (req.tags() != null) {
            Set<String> seen = new HashSet<>();
            for (String raw : req.tags()) {
                String name = raw.trim();
                if (name.isEmpty() || !seen.add(name.toLowerCase())) continue;
                tags.add(tagRepository.findByUserIdAndNameIgnoreCase(userId, name)
                        .orElseGet(() -> tagRepository.save(Tag.builder()
                                .name(name).user(userRepository.getReferenceById(userId)).build())));
            }
        }
        task.setTags(tags);
    }
}

package com.todo.repository;

import com.todo.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
    Optional<Task> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);
    long countByUserIdAndCompletedTrue(Long userId);
    long countByUserIdAndCompletedFalseAndDueDateBefore(Long userId, LocalDate date);
    long countByUserIdAndCompletedFalseAndDueDate(Long userId, LocalDate date);
    long countByCategoryId(Long categoryId);

    List<Task> findTop5ByUserIdOrderByCreatedAtDesc(Long userId);
    List<Task> findByUserIdAndDueDate(Long userId, LocalDate date);
    List<Task> findByUserIdAndCreatedAtGreaterThanEqual(Long userId, LocalDateTime from);
    List<Task> findByUserIdAndCompletedAtGreaterThanEqual(Long userId, LocalDateTime from);

    @Modifying(clearAutomatically = true)
    @Query("update Task t set t.category = null where t.category.id = :categoryId")
    int clearCategory(@Param("categoryId") Long categoryId);
}

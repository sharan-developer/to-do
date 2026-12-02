package com.todo.repository;

import com.todo.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {
    List<Tag> findByUserIdOrderByNameAsc(Long userId);
    Optional<Tag> findByIdAndUserId(Long id, Long userId);
    Optional<Tag> findByUserIdAndNameIgnoreCase(Long userId, String name);

    @Modifying
    @Query(value = "delete from task_tags where tag_id = :tagId", nativeQuery = true)
    void detachFromTasks(@Param("tagId") Long tagId);
}

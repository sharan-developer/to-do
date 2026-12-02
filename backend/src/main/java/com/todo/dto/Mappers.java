package com.todo.dto;

import com.todo.dto.AuthDtos.UserResponse;
import com.todo.dto.CategoryDtos.CategoryResponse;
import com.todo.dto.TaskDtos.TagResponse;
import com.todo.dto.TaskDtos.TaskResponse;
import com.todo.entity.Category;
import com.todo.entity.Tag;
import com.todo.entity.Task;
import com.todo.entity.User;
import java.util.Comparator;

/** Call from inside a transaction: touches lazy associations. */
public final class Mappers {
    private Mappers() {}

    public static UserResponse toUser(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getTheme());
    }

    public static CategoryResponse toCategory(Category c, Long taskCount) {
        return new CategoryResponse(c.getId(), c.getName(), c.getColor(), taskCount);
    }

    public static TagResponse toTag(Tag t) {
        return new TagResponse(t.getId(), t.getName());
    }

    public static TaskResponse toTask(Task t) {
        return new TaskResponse(
                t.getId(), t.getTitle(), t.getDescription(), t.isCompleted(), t.isImportant(),
                t.getPriority(), t.getDueDate(), t.getReminderAt(), t.getCompletedAt(),
                t.getCreatedAt(), t.getUpdatedAt(),
                t.getCategory() == null ? null : toCategory(t.getCategory(), null),
                t.getTags().stream().sorted(Comparator.comparing(Tag::getName)).map(Mappers::toTag).toList());
    }
}

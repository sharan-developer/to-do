package com.todo.controller;

import com.todo.dto.TaskDtos.TagResponse;
import com.todo.security.AuthUser;
import com.todo.service.TagService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {
    private final TagService tagService;

    public TagController(TagService tagService) { this.tagService = tagService; }

    @GetMapping
    public List<TagResponse> list(@AuthenticationPrincipal AuthUser me) { return tagService.list(me.getId()); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        tagService.delete(me.getId(), id);
    }
}

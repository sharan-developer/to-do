package com.todo.service;

import com.todo.dto.Mappers;
import com.todo.dto.TaskDtos.TagResponse;
import com.todo.entity.Tag;
import com.todo.exception.ResourceNotFoundException;
import com.todo.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TagService {
    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) { this.tagRepository = tagRepository; }

    @Transactional(readOnly = true)
    public List<TagResponse> list(Long userId) {
        return tagRepository.findByUserIdOrderByNameAsc(userId).stream().map(Mappers::toTag).toList();
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Tag tag = tagRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found"));
        tagRepository.detachFromTasks(id);
        tagRepository.delete(tag);
    }
}

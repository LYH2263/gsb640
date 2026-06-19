package com.teaching.controller;

import com.teaching.dto.*;
import com.teaching.service.DiscussionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 讨论控制器
 */
@RestController
@RequestMapping("/api/discussion")
@RequiredArgsConstructor
public class DiscussionController {

    private final DiscussionService discussionService;

    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> pageDiscussions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) String keyword) {
        return Result.success(discussionService.pageDiscussions(page, size, subjectId, keyword));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getDiscussion(@PathVariable Long id) {
        return Result.success(discussionService.getDiscussionDetail(id));
    }

    @PostMapping
    public Result<Void> createDiscussion(@Valid @RequestBody DiscussionDTO dto) {
        discussionService.createDiscussion(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteDiscussion(@PathVariable Long id) {
        discussionService.deleteDiscussion(id);
        return Result.success();
    }

    @GetMapping("/{id}/replies")
    public Result<List<Map<String, Object>>> getReplies(@PathVariable Long id) {
        return Result.success(discussionService.getReplies(id));
    }

    @PostMapping("/reply")
    public Result<Void> createReply(@Valid @RequestBody ReplyDTO dto) {
        discussionService.createReply(dto);
        return Result.success();
    }

    @DeleteMapping("/reply/{id}")
    public Result<Void> deleteReply(@PathVariable Long id) {
        discussionService.deleteReply(id);
        return Result.success();
    }
}

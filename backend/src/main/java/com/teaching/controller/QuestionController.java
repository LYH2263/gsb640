package com.teaching.controller;

import com.teaching.dto.PageResult;
import com.teaching.dto.QuestionDTO;
import com.teaching.dto.Result;
import com.teaching.entity.Question;
import com.teaching.service.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 题目控制器
 */
@RestController
@RequestMapping("/api/question")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @GetMapping("/page")
    public Result<PageResult<Question>> pageQuestions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer difficulty) {
        return Result.success(questionService.pageQuestions(page, size, subjectId, type, difficulty));
    }

    @GetMapping("/{id}")
    public Result<Question> getQuestion(@PathVariable Long id) {
        return Result.success(questionService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> createQuestion(@Valid @RequestBody QuestionDTO dto) {
        questionService.createQuestion(dto);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> updateQuestion(@Valid @RequestBody QuestionDTO dto) {
        questionService.updateQuestion(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success();
    }

    @GetMapping("/random")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<List<Question>> getRandomQuestions(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(defaultValue = "10") Integer count) {
        return Result.success(questionService.getRandomQuestions(subjectId, type, difficulty, count));
    }
}

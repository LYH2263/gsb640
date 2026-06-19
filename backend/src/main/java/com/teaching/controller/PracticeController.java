package com.teaching.controller;

import com.teaching.dto.PageResult;
import com.teaching.dto.PracticeAnswerDTO;
import com.teaching.dto.Result;
import com.teaching.entity.Question;
import com.teaching.entity.WrongQuestion;
import com.teaching.service.PracticeService;
import com.teaching.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 练习控制器
 */
@RestController
@RequestMapping("/api/practice")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class PracticeController {

    private final PracticeService practiceService;
    private final QuestionService questionService;

    @GetMapping("/random")
    public Result<Question> getRandomQuestion(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Integer difficulty) {
        return Result.success(practiceService.getRandomQuestion(subjectId, difficulty));
    }

    @PostMapping("/submit")
    public Result<Map<String, Object>> submitAnswer(@RequestBody PracticeAnswerDTO dto) {
        return Result.success(practiceService.submitAnswer(dto));
    }

    @GetMapping("/wrong/page")
    public Result<PageResult<WrongQuestion>> pageWrongQuestions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long subjectId) {
        return Result.success(practiceService.pageWrongQuestions(page, size, subjectId));
    }

    @DeleteMapping("/wrong/{id}")
    public Result<Void> removeWrongQuestion(@PathVariable Long id) {
        practiceService.removeWrongQuestion(id);
        return Result.success();
    }

    @GetMapping("/wrong/{id}/question")
    public Result<Question> getWrongQuestionDetail(@PathVariable Long id) {
        return Result.success(questionService.getById(id));
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getPracticeStatistics() {
        return Result.success(practiceService.getPracticeStatistics());
    }
}

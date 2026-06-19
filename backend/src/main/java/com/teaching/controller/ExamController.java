package com.teaching.controller;

import com.teaching.dto.*;
import com.teaching.entity.Exam;
import com.teaching.entity.ExamRecord;
import com.teaching.service.ExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 考试控制器
 */
@RestController
@RequestMapping("/api/exam")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<PageResult<Exam>> pageExams(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Integer status) {
        return Result.success(examService.pageExams(page, size, subjectId, status));
    }

    @GetMapping("/student/page")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<PageResult<Exam>> pageStudentExams(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long subjectId) {
        return Result.success(examService.pageStudentExams(page, size, subjectId));
    }

    @GetMapping("/{id}")
    public Result<Exam> getExam(@PathVariable Long id) {
        return Result.success(examService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> createExam(@Valid @RequestBody ExamDTO dto) {
        examService.createExam(dto);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> updateExam(@Valid @RequestBody ExamDTO dto) {
        examService.updateExam(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> deleteExam(@PathVariable Long id) {
        examService.deleteExam(id);
        return Result.success();
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> publishExam(@PathVariable Long id) {
        examService.publishExam(id);
        return Result.success();
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<ExamRecord> startExam(@PathVariable Long id) {
        return Result.success(examService.startExam(id));
    }

    @GetMapping("/{examId}/detail/{recordId}")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Map<String, Object>> getExamDetail(
            @PathVariable Long examId,
            @PathVariable Long recordId) {
        return Result.success(examService.getExamDetail(examId, recordId));
    }

    @PostMapping("/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<ExamRecord> submitExam(@RequestBody SubmitAnswerDTO dto) {
        return Result.success(examService.submitExam(dto));
    }

    @GetMapping("/records")
    public Result<PageResult<ExamRecord>> pageExamRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long examId) {
        return Result.success(examService.pageExamRecords(page, size, examId));
    }

    @GetMapping("/result/{recordId}")
    public Result<Map<String, Object>> getExamResult(@PathVariable Long recordId) {
        return Result.success(examService.getExamResult(recordId));
    }

    @GetMapping("/{id}/statistics")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<List<Map<String, Object>>> getExamStatistics(@PathVariable Long id) {
        return Result.success(examService.getExamStatistics(id));
    }
}

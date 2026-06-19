package com.teaching.controller;

import com.teaching.dto.Result;
import com.teaching.entity.Subject;
import com.teaching.service.SubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 科目控制器
 */
@RestController
@RequestMapping("/api/subject")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;

    @GetMapping("/list")
    public Result<List<Subject>> listSubjects() {
        return Result.success(subjectService.listAllSubjects());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> createSubject(@RequestBody Subject subject) {
        subject.setStatus(1);
        subjectService.save(subject);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateSubject(@RequestBody Subject subject) {
        subjectService.updateById(subject);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteSubject(@PathVariable Long id) {
        subjectService.removeById(id);
        return Result.success();
    }
}

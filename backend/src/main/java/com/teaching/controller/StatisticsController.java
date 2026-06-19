package com.teaching.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teaching.dto.PageResult;
import com.teaching.dto.Result;
import com.teaching.entity.*;
import com.teaching.mapper.*;
import com.teaching.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final QuestionMapper questionMapper;
    private final ExamMapper examMapper;
    private final ExamRecordMapper examRecordMapper;
    private final DiscussionMapper discussionMapper;

    @GetMapping("/admin/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getAdminOverview() {
        Map<String, Object> result = new HashMap<>();
        result.put("userCount", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getStatus, 1)));
        result.put("questionCount", questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getStatus, 1)));
        result.put("examCount", examMapper.selectCount(new LambdaQueryWrapper<Exam>().eq(Exam::getStatus, 1)));
        result.put("discussionCount", discussionMapper.selectCount(new LambdaQueryWrapper<Discussion>().eq(Discussion::getStatus, 1)));
        return Result.success(result);
    }

    @GetMapping("/teacher/overview")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Map<String, Object>> getTeacherOverview() {
        Long teacherId = userService.getCurrentUserId();
        Map<String, Object> result = new HashMap<>();
        result.put("questionCount", questionMapper.selectCount(new LambdaQueryWrapper<Question>()
                .eq(Question::getTeacherId, teacherId).eq(Question::getStatus, 1)));
        result.put("examCount", examMapper.selectCount(new LambdaQueryWrapper<Exam>()
                .eq(Exam::getTeacherId, teacherId)));
        result.put("publishedExamCount", examMapper.selectCount(new LambdaQueryWrapper<Exam>()
                .eq(Exam::getTeacherId, teacherId).eq(Exam::getStatus, 1)));
        return Result.success(result);
    }

    @GetMapping("/student/overview")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Map<String, Object>> getStudentOverview() {
        Long studentId = userService.getCurrentUserId();
        Map<String, Object> result = new HashMap<>();
        result.put("examCount", examRecordMapper.selectCount(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getStudentId, studentId).eq(ExamRecord::getStatus, 2)));
        return Result.success(result);
    }
}

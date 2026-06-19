package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.dto.ExamDTO;
import com.teaching.dto.ExamQuestionDTO;
import com.teaching.dto.PageResult;
import com.teaching.dto.SubmitAnswerDTO;
import com.teaching.entity.*;
import com.teaching.exception.BusinessException;
import com.teaching.mapper.*;
import com.teaching.service.ExamService;
import com.teaching.service.UserService;
import com.teaching.service.WrongQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 考试服务实现
 */
@Service
@RequiredArgsConstructor
public class ExamServiceImpl extends ServiceImpl<ExamMapper, Exam> implements ExamService {

    private final UserService userService;
    private final ExamQuestionMapper examQuestionMapper;
    private final ExamRecordMapper examRecordMapper;
    private final AnswerDetailMapper answerDetailMapper;
    private final QuestionMapper questionMapper;
    private final SubjectMapper subjectMapper;
    private final UserMapper userMapper;
    private final WrongQuestionService wrongQuestionService;

    @Override
    public PageResult<Exam> pageExams(Integer page, Integer size, Long subjectId, Integer status) {
        Page<Exam> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<>();
        
        String roleCode = userService.getCurrentRoleCode();
        if ("teacher".equals(roleCode)) {
            wrapper.eq(Exam::getTeacherId, userService.getCurrentUserId());
        }
        
        if (subjectId != null) {
            wrapper.eq(Exam::getSubjectId, subjectId);
        }
        if (status != null) {
            wrapper.eq(Exam::getStatus, status);
        }
        
        wrapper.orderByDesc(Exam::getCreateTime);
        Page<Exam> result = page(pageParam, wrapper);
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PageResult<Exam> pageStudentExams(Integer page, Integer size, Long subjectId) {
        Page<Exam> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Exam::getStatus, 1);
        wrapper.le(Exam::getStartTime, LocalDateTime.now());
        wrapper.ge(Exam::getEndTime, LocalDateTime.now());
        
        if (subjectId != null) {
            wrapper.eq(Exam::getSubjectId, subjectId);
        }
        
        wrapper.orderByDesc(Exam::getStartTime);
        Page<Exam> result = page(pageParam, wrapper);
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public void createExam(ExamDTO dto) {
        Exam exam = new Exam();
        exam.setName(dto.getName());
        exam.setSubjectId(dto.getSubjectId());
        exam.setTeacherId(userService.getCurrentUserId());
        exam.setDuration(dto.getDuration());
        exam.setStartTime(dto.getStartTime());
        exam.setEndTime(dto.getEndTime());
        exam.setPassScore(dto.getPassScore() != null ? dto.getPassScore() : 60);
        exam.setStatus(0);
        
        int totalScore = 0;
        if (dto.getQuestions() != null) {
            totalScore = dto.getQuestions().stream()
                    .mapToInt(ExamQuestionDTO::getScore)
                    .sum();
        }
        exam.setTotalScore(totalScore);
        
        save(exam);
        
        if (dto.getQuestions() != null && !dto.getQuestions().isEmpty()) {
            int sort = 1;
            for (ExamQuestionDTO q : dto.getQuestions()) {
                ExamQuestion eq = new ExamQuestion();
                eq.setExamId(exam.getId());
                eq.setQuestionId(q.getQuestionId());
                eq.setScore(q.getScore());
                eq.setSort(sort++);
                examQuestionMapper.insert(eq);
            }
        }
    }

    @Override
    @Transactional
    public void updateExam(ExamDTO dto) {
        Exam exam = getById(dto.getId());
        if (exam == null) {
            throw new BusinessException("考试不存在");
        }
        
        if (exam.getStatus() == 1) {
            throw new BusinessException("已发布的考试不能修改");
        }
        
        exam.setName(dto.getName());
        exam.setSubjectId(dto.getSubjectId());
        exam.setDuration(dto.getDuration());
        exam.setStartTime(dto.getStartTime());
        exam.setEndTime(dto.getEndTime());
        exam.setPassScore(dto.getPassScore());
        
        int totalScore = 0;
        if (dto.getQuestions() != null) {
            totalScore = dto.getQuestions().stream()
                    .mapToInt(ExamQuestionDTO::getScore)
                    .sum();
        }
        exam.setTotalScore(totalScore);
        
        updateById(exam);
        
        examQuestionMapper.delete(new LambdaQueryWrapper<ExamQuestion>()
                .eq(ExamQuestion::getExamId, exam.getId()));
        
        if (dto.getQuestions() != null && !dto.getQuestions().isEmpty()) {
            int sort = 1;
            for (ExamQuestionDTO q : dto.getQuestions()) {
                ExamQuestion eq = new ExamQuestion();
                eq.setExamId(exam.getId());
                eq.setQuestionId(q.getQuestionId());
                eq.setScore(q.getScore());
                eq.setSort(sort++);
                examQuestionMapper.insert(eq);
            }
        }
    }

    @Override
    @Transactional
    public void deleteExam(Long id) {
        removeById(id);
        examQuestionMapper.delete(new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, id));
    }

    @Override
    public void publishExam(Long id) {
        Exam exam = getById(id);
        if (exam == null) {
            throw new BusinessException("考试不存在");
        }
        
        long questionCount = examQuestionMapper.selectCount(
                new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, id));
        if (questionCount == 0) {
            throw new BusinessException("考试没有题目，无法发布");
        }
        
        exam.setStatus(1);
        updateById(exam);
    }

    @Override
    @Transactional
    public ExamRecord startExam(Long examId) {
        Long studentId = userService.getCurrentUserId();
        Exam exam = getById(examId);
        
        if (exam == null || exam.getStatus() != 1) {
            throw new BusinessException("考试不存在或未发布");
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(exam.getStartTime())) {
            throw new BusinessException("考试尚未开始");
        }
        if (now.isAfter(exam.getEndTime())) {
            throw new BusinessException("考试已结束");
        }
        
        ExamRecord existing = examRecordMapper.selectOne(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getExamId, examId)
                        .eq(ExamRecord::getStudentId, studentId)
                        .eq(ExamRecord::getStatus, 2));
        if (existing != null) {
            throw new BusinessException("您已完成该考试，不能重复参加");
        }
        
        ExamRecord inProgress = examRecordMapper.selectOne(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getExamId, examId)
                        .eq(ExamRecord::getStudentId, studentId)
                        .eq(ExamRecord::getStatus, 1));
        
        if (inProgress != null) {
            return inProgress;
        }
        
        ExamRecord record = new ExamRecord();
        record.setExamId(examId);
        record.setStudentId(studentId);
        record.setStatus(1);
        record.setStartTime(now);
        examRecordMapper.insert(record);
        
        return record;
    }

    @Override
    public Map<String, Object> getExamDetail(Long examId, Long recordId) {
        Exam exam = getById(examId);
        if (exam == null) {
            throw new BusinessException("考试不存在");
        }
        
        ExamRecord record = examRecordMapper.selectById(recordId);
        if (record == null || !record.getExamId().equals(examId)) {
            throw new BusinessException("考试记录不存在");
        }
        
        List<ExamQuestion> examQuestions = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>()
                        .eq(ExamQuestion::getExamId, examId)
                        .orderByAsc(ExamQuestion::getSort));
        
        List<Map<String, Object>> questions = new ArrayList<>();
        for (ExamQuestion eq : examQuestions) {
            Question question = questionMapper.selectById(eq.getQuestionId());
            if (question != null) {
                Map<String, Object> q = new HashMap<>();
                q.put("id", question.getId());
                q.put("type", question.getType());
                q.put("content", question.getContent());
                q.put("options", question.getOptions());
                q.put("score", eq.getScore());
                questions.add(q);
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("exam", exam);
        result.put("record", record);
        result.put("questions", questions);
        
        return result;
    }

    @Override
    @Transactional
    public ExamRecord submitExam(SubmitAnswerDTO dto) {
        ExamRecord record = examRecordMapper.selectById(dto.getRecordId());
        if (record == null || record.getStatus() != 1) {
            throw new BusinessException("考试记录不存在或已提交");
        }
        
        List<ExamQuestion> examQuestions = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, dto.getExamId()));
        
        Map<Long, Integer> scoreMap = examQuestions.stream()
                .collect(Collectors.toMap(ExamQuestion::getQuestionId, ExamQuestion::getScore));
        
        int totalScore = 0;
        Long studentId = record.getStudentId();
        
        for (SubmitAnswerDTO.AnswerItem item : dto.getAnswers()) {
            Question question = questionMapper.selectById(item.getQuestionId());
            if (question == null) continue;
            
            boolean isCorrect = question.getAnswer().equals(item.getAnswer());
            int score = isCorrect ? scoreMap.getOrDefault(item.getQuestionId(), 0) : 0;
            totalScore += score;
            
            AnswerDetail detail = new AnswerDetail();
            detail.setRecordId(dto.getRecordId());
            detail.setQuestionId(item.getQuestionId());
            detail.setAnswer(item.getAnswer());
            detail.setScore(score);
            detail.setIsCorrect(isCorrect ? 1 : 0);
            answerDetailMapper.insert(detail);
            
            wrongQuestionService.handleAnswer(
                    studentId, item.getQuestionId(), item.getAnswer(), isCorrect);
        }
        
        record.setScore(totalScore);
        record.setStatus(2);
        record.setSubmitTime(LocalDateTime.now());
        examRecordMapper.updateById(record);
        
        return record;
    }

    @Override
    public PageResult<ExamRecord> pageExamRecords(Integer page, Integer size, Long examId) {
        Page<ExamRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ExamRecord> wrapper = new LambdaQueryWrapper<>();
        
        String roleCode = userService.getCurrentRoleCode();
        if ("student".equals(roleCode)) {
            wrapper.eq(ExamRecord::getStudentId, userService.getCurrentUserId());
        }
        
        if (examId != null) {
            wrapper.eq(ExamRecord::getExamId, examId);
        }
        
        wrapper.eq(ExamRecord::getStatus, 2)
                .orderByDesc(ExamRecord::getSubmitTime);
        
        Page<ExamRecord> result = examRecordMapper.selectPage(pageParam, wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public Map<String, Object> getExamResult(Long recordId) {
        ExamRecord record = examRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("考试记录不存在");
        }
        
        Exam exam = getById(record.getExamId());
        
        List<AnswerDetail> details = answerDetailMapper.selectList(
                new LambdaQueryWrapper<AnswerDetail>().eq(AnswerDetail::getRecordId, recordId));
        
        List<Map<String, Object>> answers = new ArrayList<>();
        for (AnswerDetail detail : details) {
            Question question = questionMapper.selectById(detail.getQuestionId());
            if (question != null) {
                Map<String, Object> a = new HashMap<>();
                a.put("question", question);
                a.put("yourAnswer", detail.getAnswer());
                a.put("isCorrect", detail.getIsCorrect());
                a.put("score", detail.getScore());
                answers.add(a);
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("exam", exam);
        result.put("record", record);
        result.put("answers", answers);
        result.put("passed", record.getScore() >= exam.getPassScore());
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getExamStatistics(Long examId) {
        List<ExamRecord> records = examRecordMapper.selectList(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getExamId, examId)
                        .eq(ExamRecord::getStatus, 2));
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (ExamRecord record : records) {
            User student = userMapper.selectById(record.getStudentId());
            Map<String, Object> item = new HashMap<>();
            item.put("studentId", record.getStudentId());
            item.put("studentName", student != null ? student.getRealName() : "未知");
            item.put("score", record.getScore());
            item.put("submitTime", record.getSubmitTime());
            result.add(item);
        }
        
        return result;
    }
}

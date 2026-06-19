package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.teaching.dto.PageResult;
import com.teaching.dto.QuestionDTO;
import com.teaching.entity.ExamQuestion;
import com.teaching.entity.Question;
import com.teaching.exception.BusinessException;
import com.teaching.mapper.ExamQuestionMapper;
import com.teaching.mapper.QuestionMapper;
import com.teaching.service.QuestionService;
import com.teaching.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 题目服务实现
 */
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    private final UserService userService;
    private final ExamQuestionMapper examQuestionMapper;
    private final ObjectMapper objectMapper;

    @Override
    public PageResult<Question> pageQuestions(Integer page, Integer size, Long subjectId, Integer type, Integer difficulty) {
        Page<Question> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        
        String roleCode = userService.getCurrentRoleCode();
        if ("teacher".equals(roleCode)) {
            wrapper.eq(Question::getTeacherId, userService.getCurrentUserId());
        }
        
        if (subjectId != null) {
            wrapper.eq(Question::getSubjectId, subjectId);
        }
        if (type != null) {
            wrapper.eq(Question::getType, type);
        }
        if (difficulty != null) {
            wrapper.eq(Question::getDifficulty, difficulty);
        }
        
        wrapper.eq(Question::getStatus, 1)
                .orderByDesc(Question::getCreateTime);
        
        Page<Question> result = page(pageParam, wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public void createQuestion(QuestionDTO dto) {
        Question question = new Question();
        question.setSubjectId(dto.getSubjectId());
        question.setTeacherId(userService.getCurrentUserId());
        question.setType(dto.getType());
        question.setContent(dto.getContent());
        
        try {
            question.setOptions(dto.getOptions() != null ? objectMapper.writeValueAsString(dto.getOptions()) : null);
        } catch (JsonProcessingException e) {
            throw new BusinessException("选项格式错误");
        }
        
        question.setAnswer(dto.getAnswer());
        question.setAnalysis(dto.getAnalysis());
        question.setDifficulty(dto.getDifficulty());
        question.setScore(dto.getScore());
        question.setStatus(1);
        
        save(question);
    }

    @Override
    public void updateQuestion(QuestionDTO dto) {
        Question question = getById(dto.getId());
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        
        question.setSubjectId(dto.getSubjectId());
        question.setType(dto.getType());
        question.setContent(dto.getContent());
        
        try {
            question.setOptions(dto.getOptions() != null ? objectMapper.writeValueAsString(dto.getOptions()) : null);
        } catch (JsonProcessingException e) {
            throw new BusinessException("选项格式错误");
        }
        
        question.setAnswer(dto.getAnswer());
        question.setAnalysis(dto.getAnalysis());
        question.setDifficulty(dto.getDifficulty());
        question.setScore(dto.getScore());
        
        updateById(question);
    }

    @Override
    public void deleteQuestion(Long id) {
        removeById(id);
    }

    @Override
    public List<Question> getRandomQuestions(Long subjectId, Integer type, Integer difficulty, Integer count) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getStatus, 1);
        
        if (subjectId != null) {
            wrapper.eq(Question::getSubjectId, subjectId);
        }
        if (type != null) {
            wrapper.eq(Question::getType, type);
        }
        if (difficulty != null) {
            wrapper.eq(Question::getDifficulty, difficulty);
        }
        
        List<Question> all = list(wrapper);
        Collections.shuffle(all);
        
        return all.stream().limit(count).toList();
    }

    @Override
    public List<Question> getQuestionsByExamId(Long examId) {
        List<ExamQuestion> examQuestions = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>()
                        .eq(ExamQuestion::getExamId, examId)
                        .orderByAsc(ExamQuestion::getSort));
        
        if (examQuestions.isEmpty()) {
            return List.of();
        }
        
        List<Long> questionIds = examQuestions.stream().map(ExamQuestion::getQuestionId).toList();
        return listByIds(questionIds);
    }
}

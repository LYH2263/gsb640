package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.dto.PageResult;
import com.teaching.dto.QuestionDTO;
import com.teaching.entity.Question;

import java.util.List;

/**
 * 题目服务接口
 */
public interface QuestionService extends IService<Question> {
    
    PageResult<Question> pageQuestions(Integer page, Integer size, Long subjectId, Integer type, Integer difficulty);
    
    void createQuestion(QuestionDTO dto);
    
    void updateQuestion(QuestionDTO dto);
    
    void deleteQuestion(Long id);
    
    List<Question> getRandomQuestions(Long subjectId, Integer type, Integer difficulty, Integer count);
    
    List<Question> getQuestionsByExamId(Long examId);
}

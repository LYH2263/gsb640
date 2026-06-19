package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.dto.PageResult;
import com.teaching.entity.Question;
import com.teaching.entity.WrongQuestion;

import java.util.Map;

public interface WrongQuestionService extends IService<WrongQuestion> {

    Map<String, Object> handleWrongQuestion(Long studentId, Long questionId, String answer, boolean isCorrect);

    PageResult<WrongQuestion> pageWrongQuestions(Long studentId, Integer page, Integer size, Long subjectId);

    void removeWrongQuestion(Long id);

    long countWrongQuestions(Long studentId);
}

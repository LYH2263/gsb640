package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.entity.WrongQuestion;

public interface WrongQuestionService extends IService<WrongQuestion> {
    
    boolean handleWrongQuestion(Long studentId, Long questionId, String answer, boolean isCorrect);
}

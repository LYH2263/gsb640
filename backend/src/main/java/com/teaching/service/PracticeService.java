package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.dto.PageResult;
import com.teaching.dto.PracticeAnswerDTO;
import com.teaching.entity.PracticeRecord;
import com.teaching.entity.Question;
import com.teaching.entity.WrongQuestion;

import java.util.Map;

/**
 * 练习服务接口
 */
public interface PracticeService extends IService<PracticeRecord> {
    
    Question getRandomQuestion(Long subjectId, Integer difficulty);
    
    Map<String, Object> submitAnswer(PracticeAnswerDTO dto);
    
    PageResult<WrongQuestion> pageWrongQuestions(Integer page, Integer size, Long subjectId);
    
    void removeWrongQuestion(Long id);
    
    Map<String, Object> getPracticeStatistics();
}

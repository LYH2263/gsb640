package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.dto.ExamDTO;
import com.teaching.dto.PageResult;
import com.teaching.dto.SubmitAnswerDTO;
import com.teaching.entity.Exam;
import com.teaching.entity.ExamRecord;

import java.util.List;
import java.util.Map;

/**
 * 考试服务接口
 */
public interface ExamService extends IService<Exam> {
    
    PageResult<Exam> pageExams(Integer page, Integer size, Long subjectId, Integer status);
    
    PageResult<Exam> pageStudentExams(Integer page, Integer size, Long subjectId);
    
    void createExam(ExamDTO dto);
    
    void updateExam(ExamDTO dto);
    
    void deleteExam(Long id);
    
    void publishExam(Long id);
    
    ExamRecord startExam(Long examId);
    
    Map<String, Object> getExamDetail(Long examId, Long recordId);
    
    ExamRecord submitExam(SubmitAnswerDTO dto);
    
    PageResult<ExamRecord> pageExamRecords(Integer page, Integer size, Long examId);
    
    Map<String, Object> getExamResult(Long recordId);
    
    List<Map<String, Object>> getExamStatistics(Long examId);
}

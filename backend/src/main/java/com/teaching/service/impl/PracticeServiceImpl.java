package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.dto.PageResult;
import com.teaching.dto.PracticeAnswerDTO;
import com.teaching.entity.PracticeRecord;
import com.teaching.entity.Question;
import com.teaching.entity.WrongQuestion;
import com.teaching.mapper.PracticeRecordMapper;
import com.teaching.mapper.QuestionMapper;
import com.teaching.service.PracticeService;
import com.teaching.service.UserService;
import com.teaching.service.WrongQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PracticeServiceImpl extends ServiceImpl<PracticeRecordMapper, PracticeRecord> implements PracticeService {

    private final UserService userService;
    private final QuestionMapper questionMapper;
    private final WrongQuestionService wrongQuestionService;

    @Override
    public Question getRandomQuestion(Long subjectId, Integer difficulty) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getStatus, 1);
        
        if (subjectId != null) {
            wrapper.eq(Question::getSubjectId, subjectId);
        }
        if (difficulty != null) {
            wrapper.eq(Question::getDifficulty, difficulty);
        }
        
        List<Question> questions = questionMapper.selectList(wrapper);
        if (questions.isEmpty()) {
            return null;
        }
        
        Collections.shuffle(questions);
        return questions.get(0);
    }

    @Override
    @Transactional
    public Map<String, Object> submitAnswer(PracticeAnswerDTO dto) {
        Long studentId = userService.getCurrentUserId();
        Question question = questionMapper.selectById(dto.getQuestionId());
        
        boolean isCorrect = question.getAnswer().equals(dto.getAnswer());
        
        PracticeRecord record = new PracticeRecord();
        record.setStudentId(studentId);
        record.setQuestionId(dto.getQuestionId());
        record.setAnswer(dto.getAnswer());
        record.setIsCorrect(isCorrect ? 1 : 0);
        save(record);
        
        Map<String, Object> wrongResult = wrongQuestionService.handleWrongQuestion(
                studentId, dto.getQuestionId(), dto.getAnswer(), isCorrect);
        
        Map<String, Object> result = new HashMap<>();
        result.put("isCorrect", isCorrect);
        result.put("correctAnswer", question.getAnswer());
        result.put("analysis", question.getAnalysis());
        result.put("addedToWrongBook", wrongResult.get("addedToWrongBook"));
        result.put("removedFromWrongBook", wrongResult.get("removedFromWrongBook"));
        
        return result;
    }

    @Override
    public PageResult<WrongQuestion> pageWrongQuestions(Integer page, Integer size, Long subjectId) {
        Long studentId = userService.getCurrentUserId();
        return wrongQuestionService.pageWrongQuestions(studentId, page, size, subjectId);
    }

    @Override
    public void removeWrongQuestion(Long id) {
        wrongQuestionService.removeWrongQuestion(id);
    }

    @Override
    public Map<String, Object> getPracticeStatistics() {
        Long studentId = userService.getCurrentUserId();
        
        long totalCount = count(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getStudentId, studentId));
        
        long correctCount = count(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getStudentId, studentId)
                .eq(PracticeRecord::getIsCorrect, 1));
        
        long wrongCount = wrongQuestionService.countWrongQuestions(studentId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", totalCount);
        result.put("correctCount", correctCount);
        result.put("wrongCount", wrongCount);
        result.put("accuracy", totalCount > 0 ? (correctCount * 100.0 / totalCount) : 0);
        
        return result;
    }
}

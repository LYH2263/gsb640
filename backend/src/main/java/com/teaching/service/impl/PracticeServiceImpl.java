package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.dto.PageResult;
import com.teaching.dto.PracticeAnswerDTO;
import com.teaching.entity.PracticeRecord;
import com.teaching.entity.Question;
import com.teaching.entity.WrongQuestion;
import com.teaching.mapper.PracticeRecordMapper;
import com.teaching.mapper.QuestionMapper;
import com.teaching.mapper.WrongQuestionMapper;
import com.teaching.service.PracticeService;
import com.teaching.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 练习服务实现
 */
@Service
@RequiredArgsConstructor
public class PracticeServiceImpl extends ServiceImpl<PracticeRecordMapper, PracticeRecord> implements PracticeService {

    private final UserService userService;
    private final QuestionMapper questionMapper;
    private final WrongQuestionMapper wrongQuestionMapper;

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
        
        if (!isCorrect) {
            WrongQuestion wrong = wrongQuestionMapper.selectOne(
                    new LambdaQueryWrapper<WrongQuestion>()
                            .eq(WrongQuestion::getStudentId, studentId)
                            .eq(WrongQuestion::getQuestionId, dto.getQuestionId()));
            
            if (wrong == null) {
                wrong = new WrongQuestion();
                wrong.setStudentId(studentId);
                wrong.setQuestionId(dto.getQuestionId());
                wrong.setWrongCount(1);
                wrong.setLastAnswer(dto.getAnswer());
                wrongQuestionMapper.insert(wrong);
            } else {
                wrong.setWrongCount(wrong.getWrongCount() + 1);
                wrong.setLastAnswer(dto.getAnswer());
                wrongQuestionMapper.updateById(wrong);
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("isCorrect", isCorrect);
        result.put("correctAnswer", question.getAnswer());
        result.put("analysis", question.getAnalysis());
        
        return result;
    }

    @Override
    public PageResult<WrongQuestion> pageWrongQuestions(Integer page, Integer size, Long subjectId) {
        Long studentId = userService.getCurrentUserId();
        
        Page<WrongQuestion> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getStudentId, studentId);
        
        if (subjectId != null) {
            List<Long> questionIds = questionMapper.selectList(
                    new LambdaQueryWrapper<Question>().eq(Question::getSubjectId, subjectId))
                    .stream().map(Question::getId).toList();
            if (questionIds.isEmpty()) {
                return new PageResult<>(List.of(), 0L, (long) page, (long) size);
            }
            wrapper.in(WrongQuestion::getQuestionId, questionIds);
        }
        
        wrapper.orderByDesc(WrongQuestion::getUpdateTime);
        Page<WrongQuestion> result = wrongQuestionMapper.selectPage(pageParam, wrapper);
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public void removeWrongQuestion(Long id) {
        wrongQuestionMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> getPracticeStatistics() {
        Long studentId = userService.getCurrentUserId();
        
        long totalCount = count(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getStudentId, studentId));
        
        long correctCount = count(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getStudentId, studentId)
                .eq(PracticeRecord::getIsCorrect, 1));
        
        long wrongCount = wrongQuestionMapper.selectCount(
                new LambdaQueryWrapper<WrongQuestion>().eq(WrongQuestion::getStudentId, studentId));
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", totalCount);
        result.put("correctCount", correctCount);
        result.put("wrongCount", wrongCount);
        result.put("accuracy", totalCount > 0 ? (correctCount * 100.0 / totalCount) : 0);
        
        return result;
    }
}

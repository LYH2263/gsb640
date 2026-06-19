package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.entity.WrongQuestion;
import com.teaching.mapper.WrongQuestionMapper;
import com.teaching.service.WrongQuestionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WrongQuestionServiceImpl extends ServiceImpl<WrongQuestionMapper, WrongQuestion> implements WrongQuestionService {

    @Override
    @Transactional
    public boolean handleWrongQuestion(Long studentId, Long questionId, String answer, boolean isCorrect) {
        WrongQuestion existing = getOne(new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getStudentId, studentId)
                .eq(WrongQuestion::getQuestionId, questionId));

        if (!isCorrect) {
            if (existing == null) {
                WrongQuestion wrong = new WrongQuestion();
                wrong.setStudentId(studentId);
                wrong.setQuestionId(questionId);
                wrong.setWrongCount(1);
                wrong.setLastAnswer(answer);
                save(wrong);
            } else {
                existing.setWrongCount(existing.getWrongCount() + 1);
                existing.setLastAnswer(answer);
                updateById(existing);
            }
            return false;
        } else {
            if (existing != null) {
                removeById(existing.getId());
                return true;
            }
            return false;
        }
    }
}

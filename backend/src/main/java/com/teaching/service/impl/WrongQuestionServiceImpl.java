package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.entity.WrongQuestion;
import com.teaching.mapper.WrongQuestionMapper;
import com.teaching.service.WrongQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 错题本服务实现
 * 练习与在线考试均通过本 Service 完成错题收录/清除，禁止其它地方直接操作错题本表。
 */
@Service
@RequiredArgsConstructor
public class WrongQuestionServiceImpl extends ServiceImpl<WrongQuestionMapper, WrongQuestion>
        implements WrongQuestionService {

    @Override
    @Transactional
    public void recordWrong(Long studentId, Long questionId, String answer) {
        if (studentId == null || questionId == null) {
            return;
        }

        WrongQuestion wrong = baseMapper.selectOne(
                new LambdaQueryWrapper<WrongQuestion>()
                        .eq(WrongQuestion::getStudentId, studentId)
                        .eq(WrongQuestion::getQuestionId, questionId));

        if (wrong == null) {
            wrong = new WrongQuestion();
            wrong.setStudentId(studentId);
            wrong.setQuestionId(questionId);
            wrong.setWrongCount(1);
            wrong.setLastAnswer(answer);
            baseMapper.insert(wrong);
        } else {
            wrong.setWrongCount((wrong.getWrongCount() == null ? 0 : wrong.getWrongCount()) + 1);
            wrong.setLastAnswer(answer);
            baseMapper.updateById(wrong);
        }
    }

    @Override
    @Transactional
    public boolean removeIfPresent(Long studentId, Long questionId) {
        if (studentId == null || questionId == null) {
            return false;
        }
        int deleted = baseMapper.delete(
                new LambdaQueryWrapper<WrongQuestion>()
                        .eq(WrongQuestion::getStudentId, studentId)
                        .eq(WrongQuestion::getQuestionId, questionId));
        return deleted > 0;
    }

    @Override
    @Transactional
    public boolean handleAnswer(Long studentId, Long questionId, String answer, boolean isCorrect) {
        if (isCorrect) {
            return removeIfPresent(studentId, questionId);
        }
        recordWrong(studentId, questionId, answer);
        return false;
    }
}

package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.dto.PageResult;
import com.teaching.entity.Question;
import com.teaching.entity.WrongQuestion;
import com.teaching.mapper.QuestionMapper;
import com.teaching.mapper.WrongQuestionMapper;
import com.teaching.service.WrongQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WrongQuestionServiceImpl extends ServiceImpl<WrongQuestionMapper, WrongQuestion> implements WrongQuestionService {

    private final QuestionMapper questionMapper;

    @Override
    @Transactional
    public Map<String, Object> handleWrongQuestion(Long studentId, Long questionId, String answer, boolean isCorrect) {
        Map<String, Object> result = new HashMap<>();
        result.put("addedToWrongBook", false);
        result.put("removedFromWrongBook", false);

        WrongQuestion existing = getOne(
                new LambdaQueryWrapper<WrongQuestion>()
                        .eq(WrongQuestion::getStudentId, studentId)
                        .eq(WrongQuestion::getQuestionId, questionId));

        if (isCorrect) {
            if (existing != null) {
                removeById(existing.getId());
                result.put("removedFromWrongBook", true);
            }
        } else {
            if (existing == null) {
                WrongQuestion wrong = new WrongQuestion();
                wrong.setStudentId(studentId);
                wrong.setQuestionId(questionId);
                wrong.setWrongCount(1);
                wrong.setLastAnswer(answer);
                save(wrong);
                result.put("addedToWrongBook", true);
            } else {
                existing.setWrongCount(existing.getWrongCount() + 1);
                existing.setLastAnswer(answer);
                updateById(existing);
                result.put("addedToWrongBook", true);
            }
        }

        return result;
    }

    @Override
    public PageResult<WrongQuestion> pageWrongQuestions(Long studentId, Integer page, Integer size, Long subjectId) {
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
        Page<WrongQuestion> result = page(pageParam, wrapper);

        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public void removeWrongQuestion(Long id) {
        removeById(id);
    }

    @Override
    public long countWrongQuestions(Long studentId) {
        return count(new LambdaQueryWrapper<WrongQuestion>().eq(WrongQuestion::getStudentId, studentId));
    }
}

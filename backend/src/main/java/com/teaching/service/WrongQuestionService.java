package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.entity.WrongQuestion;

/**
 * 错题本服务接口
 * 统一封装练习与考试场景下的错题收录与清除逻辑，
 * 业务判断（是否新增、是否累加、是否移除）均在本 Service 层完成，
 * 调用方仅传入学生、题目与答题信息，禁止在多处重复实现。
 */
public interface WrongQuestionService extends IService<WrongQuestion> {

    /**
     * 答错时收录错题：不存在则新增，存在则错题次数 +1 并更新最近一次答案。
     *
     * @param studentId  学生 ID
     * @param questionId 题目 ID
     * @param answer     学生提交的错误答案
     */
    void recordWrong(Long studentId, Long questionId, String answer);

    /**
     * 答对时若错题本中存在该题，则将其移除。
     *
     * @param studentId  学生 ID
     * @param questionId 题目 ID
     * @return 是否真的从错题本中移除了一条记录（用于前端给出明确提示）
     */
    boolean removeIfPresent(Long studentId, Long questionId);

    /**
     * 根据答题对错统一处理错题本：错则收录，对则尝试移除。
     *
     * @param studentId  学生 ID
     * @param questionId 题目 ID
     * @param answer     学生提交的答案
     * @param isCorrect  是否回答正确
     * @return 当 isCorrect=true 且确实从错题本移除时返回 true，否则 false
     */
    boolean handleAnswer(Long studentId, Long questionId, String answer, boolean isCorrect);
}

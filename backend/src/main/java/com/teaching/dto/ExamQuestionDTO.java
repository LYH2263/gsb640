package com.teaching.dto;

import lombok.Data;

/**
 * 考试题目DTO
 */
@Data
public class ExamQuestionDTO {
    private Long questionId;
    private Integer score;
    private Integer sort;
}

package com.teaching.dto;

import lombok.Data;
import java.util.List;

/**
 * 提交答案DTO
 */
@Data
public class SubmitAnswerDTO {
    private Long examId;
    private Long recordId;
    private List<AnswerItem> answers;
    
    @Data
    public static class AnswerItem {
        private Long questionId;
        private String answer;
    }
}

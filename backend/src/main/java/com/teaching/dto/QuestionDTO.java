package com.teaching.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

/**
 * 题目DTO
 */
@Data
public class QuestionDTO {
    private Long id;
    
    @NotNull(message = "科目不能为空")
    private Long subjectId;
    
    @NotNull(message = "题型不能为空")
    private Integer type;
    
    @NotBlank(message = "题目内容不能为空")
    private String content;
    
    private List<String> options;
    
    @NotBlank(message = "答案不能为空")
    private String answer;
    
    private String analysis;
    
    @NotNull(message = "难度不能为空")
    private Integer difficulty;
    
    @NotNull(message = "分值不能为空")
    private Integer score;
}

package com.teaching.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 考试DTO
 */
@Data
public class ExamDTO {
    private Long id;
    
    @NotBlank(message = "考试名称不能为空")
    private String name;
    
    @NotNull(message = "科目不能为空")
    private Long subjectId;
    
    @NotNull(message = "考试时长不能为空")
    private Integer duration;
    
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
    
    private Integer passScore;
    
    private List<ExamQuestionDTO> questions;
}

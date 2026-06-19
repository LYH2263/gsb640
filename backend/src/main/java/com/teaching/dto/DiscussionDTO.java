package com.teaching.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 讨论帖子DTO
 */
@Data
public class DiscussionDTO {
    private Long id;
    
    @NotNull(message = "科目不能为空")
    private Long subjectId;
    
    @NotBlank(message = "标题不能为空")
    private String title;
    
    @NotBlank(message = "内容不能为空")
    private String content;
}

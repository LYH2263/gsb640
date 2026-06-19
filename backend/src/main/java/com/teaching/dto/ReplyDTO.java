package com.teaching.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 回复DTO
 */
@Data
public class ReplyDTO {
    @NotNull(message = "讨论ID不能为空")
    private Long discussionId;
    
    private Long parentId;
    
    @NotBlank(message = "回复内容不能为空")
    private String content;
}

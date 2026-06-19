package com.teaching.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 讨论回复实体类
 */
@Data
@TableName("tb_discussion_reply")
public class DiscussionReply {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long discussionId;
    
    private Long userId;
    
    private Long parentId;
    
    private String content;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

package com.teaching.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 讨论帖子实体类
 */
@Data
@TableName("tb_discussion")
public class Discussion {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long subjectId;
    
    private String title;
    
    private String content;
    
    private Integer viewCount;
    
    private Integer replyCount;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

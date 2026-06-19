package com.teaching.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 题目实体类
 */
@Data
@TableName("tb_question")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long subjectId;
    
    private Long teacherId;
    
    private Integer type;
    
    private String content;
    
    private String options;
    
    private String answer;
    
    private String analysis;
    
    private Integer difficulty;
    
    private Integer score;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

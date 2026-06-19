package com.teaching.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 考试实体类
 */
@Data
@TableName("tb_exam")
public class Exam {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private Long subjectId;
    
    private Long teacherId;
    
    private Integer totalScore;
    
    private Integer passScore;
    
    private Integer duration;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

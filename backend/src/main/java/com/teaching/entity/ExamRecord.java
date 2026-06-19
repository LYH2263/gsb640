package com.teaching.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 考试记录实体类
 */
@Data
@TableName("tb_exam_record")
public class ExamRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long examId;
    
    private Long studentId;
    
    private Integer score;
    
    private Integer status;
    
    private LocalDateTime startTime;
    
    private LocalDateTime submitTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

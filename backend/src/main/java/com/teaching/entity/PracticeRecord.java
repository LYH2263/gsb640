package com.teaching.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 练习记录实体类
 */
@Data
@TableName("tb_practice_record")
public class PracticeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long studentId;
    
    private Long questionId;
    
    private String answer;
    
    private Integer isCorrect;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

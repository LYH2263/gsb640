package com.teaching.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 错题本实体类
 */
@Data
@TableName("tb_wrong_question")
public class WrongQuestion {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long studentId;
    
    private Long questionId;
    
    private Integer wrongCount;
    
    private String lastAnswer;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

package com.teaching.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 答题详情实体类
 */
@Data
@TableName("tb_answer_detail")
public class AnswerDetail {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long recordId;
    
    private Long questionId;
    
    private String answer;
    
    private Integer score;
    
    private Integer isCorrect;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

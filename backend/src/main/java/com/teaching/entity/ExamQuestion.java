package com.teaching.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 考试题目关联实体类
 */
@Data
@TableName("tb_exam_question")
public class ExamQuestion {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long examId;
    
    private Long questionId;
    
    private Integer score;
    
    private Integer sort;
}

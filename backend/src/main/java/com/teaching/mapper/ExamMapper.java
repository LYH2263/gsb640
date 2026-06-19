package com.teaching.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teaching.entity.Exam;
import org.apache.ibatis.annotations.Mapper;

/**
 * 考试Mapper
 */
@Mapper
public interface ExamMapper extends BaseMapper<Exam> {
}

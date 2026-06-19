package com.teaching.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teaching.entity.Subject;
import org.apache.ibatis.annotations.Mapper;

/**
 * 科目Mapper
 */
@Mapper
public interface SubjectMapper extends BaseMapper<Subject> {
}

package com.teaching.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teaching.entity.PracticeRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 练习记录Mapper
 */
@Mapper
public interface PracticeRecordMapper extends BaseMapper<PracticeRecord> {
}

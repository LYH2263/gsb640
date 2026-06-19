package com.teaching.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teaching.entity.Discussion;
import org.apache.ibatis.annotations.Mapper;

/**
 * 讨论Mapper
 */
@Mapper
public interface DiscussionMapper extends BaseMapper<Discussion> {
}

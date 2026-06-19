package com.teaching.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teaching.entity.DiscussionReply;
import org.apache.ibatis.annotations.Mapper;

/**
 * 讨论回复Mapper
 */
@Mapper
public interface DiscussionReplyMapper extends BaseMapper<DiscussionReply> {
}

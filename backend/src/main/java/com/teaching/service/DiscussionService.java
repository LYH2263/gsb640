package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.dto.DiscussionDTO;
import com.teaching.dto.PageResult;
import com.teaching.dto.ReplyDTO;
import com.teaching.entity.Discussion;
import com.teaching.entity.DiscussionReply;

import java.util.List;
import java.util.Map;

/**
 * 讨论服务接口
 */
public interface DiscussionService extends IService<Discussion> {
    
    PageResult<Map<String, Object>> pageDiscussions(Integer page, Integer size, Long subjectId, String keyword);
    
    void createDiscussion(DiscussionDTO dto);
    
    void deleteDiscussion(Long id);
    
    Map<String, Object> getDiscussionDetail(Long id);
    
    List<Map<String, Object>> getReplies(Long discussionId);
    
    void createReply(ReplyDTO dto);
    
    void deleteReply(Long id);
}

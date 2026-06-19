package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.dto.DiscussionDTO;
import com.teaching.dto.PageResult;
import com.teaching.dto.ReplyDTO;
import com.teaching.entity.Discussion;
import com.teaching.entity.DiscussionReply;
import com.teaching.entity.User;
import com.teaching.exception.BusinessException;
import com.teaching.mapper.DiscussionMapper;
import com.teaching.mapper.DiscussionReplyMapper;
import com.teaching.mapper.UserMapper;
import com.teaching.service.DiscussionService;
import com.teaching.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 讨论服务实现
 */
@Service
@RequiredArgsConstructor
public class DiscussionServiceImpl extends ServiceImpl<DiscussionMapper, Discussion> implements DiscussionService {

    private final UserService userService;
    private final DiscussionReplyMapper replyMapper;
    private final UserMapper userMapper;

    @Override
    public PageResult<Map<String, Object>> pageDiscussions(Integer page, Integer size, Long subjectId, String keyword) {
        Page<Discussion> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Discussion> wrapper = new LambdaQueryWrapper<>();
        
        if (subjectId != null) {
            wrapper.eq(Discussion::getSubjectId, subjectId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Discussion::getTitle, keyword)
                    .or().like(Discussion::getContent, keyword));
        }
        
        wrapper.eq(Discussion::getStatus, 1)
                .orderByDesc(Discussion::getCreateTime);
        
        Page<Discussion> result = page(pageParam, wrapper);
        
        List<Map<String, Object>> records = result.getRecords().stream().map(d -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", d.getId());
            map.put("title", d.getTitle());
            map.put("content", d.getContent());
            map.put("subjectId", d.getSubjectId());
            map.put("viewCount", d.getViewCount());
            map.put("replyCount", d.getReplyCount());
            map.put("createTime", d.getCreateTime());
            
            User user = userMapper.selectById(d.getUserId());
            map.put("userId", d.getUserId());
            map.put("userName", user != null ? user.getRealName() : "未知用户");
            
            return map;
        }).collect(Collectors.toList());
        
        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public void createDiscussion(DiscussionDTO dto) {
        Discussion discussion = new Discussion();
        discussion.setUserId(userService.getCurrentUserId());
        discussion.setSubjectId(dto.getSubjectId());
        discussion.setTitle(dto.getTitle());
        discussion.setContent(dto.getContent());
        discussion.setViewCount(0);
        discussion.setReplyCount(0);
        discussion.setStatus(1);
        save(discussion);
    }

    @Override
    public void deleteDiscussion(Long id) {
        Discussion discussion = getById(id);
        if (discussion == null) {
            throw new BusinessException("讨论不存在");
        }
        
        Long currentUserId = userService.getCurrentUserId();
        String roleCode = userService.getCurrentRoleCode();
        
        if (!discussion.getUserId().equals(currentUserId) && !"admin".equals(roleCode)) {
            throw new BusinessException("无权删除此讨论");
        }
        
        removeById(id);
    }

    @Override
    @Transactional
    public Map<String, Object> getDiscussionDetail(Long id) {
        Discussion discussion = getById(id);
        if (discussion == null) {
            throw new BusinessException("讨论不存在");
        }
        
        discussion.setViewCount(discussion.getViewCount() + 1);
        updateById(discussion);
        
        User user = userMapper.selectById(discussion.getUserId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", discussion.getId());
        result.put("title", discussion.getTitle());
        result.put("content", discussion.getContent());
        result.put("subjectId", discussion.getSubjectId());
        result.put("viewCount", discussion.getViewCount());
        result.put("replyCount", discussion.getReplyCount());
        result.put("createTime", discussion.getCreateTime());
        result.put("userId", discussion.getUserId());
        result.put("userName", user != null ? user.getRealName() : "未知用户");
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getReplies(Long discussionId) {
        List<DiscussionReply> replies = replyMapper.selectList(
                new LambdaQueryWrapper<DiscussionReply>()
                        .eq(DiscussionReply::getDiscussionId, discussionId)
                        .eq(DiscussionReply::getStatus, 1)
                        .orderByAsc(DiscussionReply::getCreateTime));
        
        return replies.stream().map(r -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("content", r.getContent());
            map.put("parentId", r.getParentId());
            map.put("createTime", r.getCreateTime());
            
            User user = userMapper.selectById(r.getUserId());
            map.put("userId", r.getUserId());
            map.put("userName", user != null ? user.getRealName() : "未知用户");
            
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void createReply(ReplyDTO dto) {
        Discussion discussion = getById(dto.getDiscussionId());
        if (discussion == null) {
            throw new BusinessException("讨论不存在");
        }
        
        DiscussionReply reply = new DiscussionReply();
        reply.setDiscussionId(dto.getDiscussionId());
        reply.setUserId(userService.getCurrentUserId());
        reply.setParentId(dto.getParentId());
        reply.setContent(dto.getContent());
        reply.setStatus(1);
        replyMapper.insert(reply);
        
        discussion.setReplyCount(discussion.getReplyCount() + 1);
        updateById(discussion);
    }

    @Override
    public void deleteReply(Long id) {
        DiscussionReply reply = replyMapper.selectById(id);
        if (reply == null) {
            throw new BusinessException("回复不存在");
        }
        
        Long currentUserId = userService.getCurrentUserId();
        String roleCode = userService.getCurrentRoleCode();
        
        if (!reply.getUserId().equals(currentUserId) && !"admin".equals(roleCode) && !"teacher".equals(roleCode)) {
            throw new BusinessException("无权删除此回复");
        }
        
        replyMapper.deleteById(id);
        
        Discussion discussion = getById(reply.getDiscussionId());
        if (discussion != null) {
            discussion.setReplyCount(Math.max(0, discussion.getReplyCount() - 1));
            updateById(discussion);
        }
    }
}

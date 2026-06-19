package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.dto.PageResult;
import com.teaching.entity.Resource;
import com.teaching.exception.BusinessException;
import com.teaching.mapper.ResourceMapper;
import com.teaching.service.ResourceService;
import com.teaching.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 资源服务实现
 */
@Service
@RequiredArgsConstructor
public class ResourceServiceImpl extends ServiceImpl<ResourceMapper, Resource> implements ResourceService {

    private final UserService userService;

    @Override
    public PageResult<Resource> pageResources(Integer page, Integer size, Long subjectId, String type) {
        Page<Resource> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Resource> wrapper = new LambdaQueryWrapper<>();
        
        if (subjectId != null) {
            wrapper.eq(Resource::getSubjectId, subjectId);
        }
        if (StringUtils.hasText(type)) {
            wrapper.eq(Resource::getType, type);
        }
        
        wrapper.eq(Resource::getStatus, 1)
                .orderByDesc(Resource::getCreateTime);
        
        Page<Resource> result = page(pageParam, wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public void createResource(Resource resource) {
        resource.setTeacherId(userService.getCurrentUserId());
        resource.setDownloadCount(0);
        resource.setStatus(1);
        save(resource);
    }

    @Override
    public void updateResource(Resource resource) {
        Resource existing = getById(resource.getId());
        if (existing == null) {
            throw new BusinessException("资源不存在");
        }
        
        existing.setSubjectId(resource.getSubjectId());
        existing.setTitle(resource.getTitle());
        existing.setDescription(resource.getDescription());
        existing.setType(resource.getType());
        existing.setUrl(resource.getUrl());
        updateById(existing);
    }

    @Override
    public void deleteResource(Long id) {
        removeById(id);
    }

    @Override
    public void incrementDownloadCount(Long id) {
        Resource resource = getById(id);
        if (resource != null) {
            resource.setDownloadCount(resource.getDownloadCount() + 1);
            updateById(resource);
        }
    }
}

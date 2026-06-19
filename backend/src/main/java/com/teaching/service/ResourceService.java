package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.dto.PageResult;
import com.teaching.entity.Resource;

/**
 * 资源服务接口
 */
public interface ResourceService extends IService<Resource> {
    
    PageResult<Resource> pageResources(Integer page, Integer size, Long subjectId, String type);
    
    void createResource(Resource resource);
    
    void updateResource(Resource resource);
    
    void deleteResource(Long id);
    
    void incrementDownloadCount(Long id);
}

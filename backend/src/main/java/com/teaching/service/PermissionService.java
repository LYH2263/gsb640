package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.entity.Permission;

import java.util.List;

/**
 * 权限服务接口
 */
public interface PermissionService extends IService<Permission> {
    
    List<Permission> getPermissionsByUserId(Long userId);
    
    List<Permission> getMenuTree(Long userId);
    
    List<Permission> getAllMenuTree();
}

package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.entity.Permission;
import com.teaching.mapper.PermissionMapper;
import com.teaching.service.PermissionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Override
    public List<Permission> getPermissionsByUserId(Long userId) {
        return baseMapper.selectByUserId(userId);
    }

    @Override
    public List<Permission> getMenuTree(Long userId) {
        List<Permission> permissions = baseMapper.selectByUserId(userId);
        return buildTree(permissions);
    }

    @Override
    public List<Permission> getAllMenuTree() {
        List<Permission> permissions = list(new LambdaQueryWrapper<Permission>()
                .eq(Permission::getStatus, 1)
                .orderByAsc(Permission::getSort));
        return buildTree(permissions);
    }

    private List<Permission> buildTree(List<Permission> permissions) {
        List<Permission> roots = permissions.stream()
                .filter(p -> p.getParentId() == null || p.getParentId() == 0)
                .collect(Collectors.toList());
        
        roots.forEach(root -> setChildren(root, permissions));
        return roots;
    }

    private void setChildren(Permission parent, List<Permission> all) {
        List<Permission> children = all.stream()
                .filter(p -> parent.getId().equals(p.getParentId()))
                .collect(Collectors.toList());
        
        if (!children.isEmpty()) {
            children.forEach(child -> setChildren(child, all));
        }
    }
}

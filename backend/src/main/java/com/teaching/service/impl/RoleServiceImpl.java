package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.entity.Role;
import com.teaching.mapper.RoleMapper;
import com.teaching.service.RoleService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 角色服务实现
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Override
    public List<Role> listAllRoles() {
        return list(new LambdaQueryWrapper<Role>()
                .eq(Role::getStatus, 1)
                .orderByAsc(Role::getId));
    }

    @Override
    public Role getRoleByCode(String roleCode) {
        return lambdaQuery()
                .eq(Role::getRoleCode, roleCode)
                .eq(Role::getStatus, 1)
                .one();
    }
}

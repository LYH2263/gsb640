package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.entity.Role;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService extends IService<Role> {
    
    List<Role> listAllRoles();
    
    Role getRoleByCode(String roleCode);
}

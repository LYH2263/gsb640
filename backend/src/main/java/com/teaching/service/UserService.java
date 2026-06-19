package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.dto.LoginRequest;
import com.teaching.dto.LoginResponse;
import com.teaching.dto.PageResult;
import com.teaching.dto.UserDTO;
import com.teaching.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {
    
    LoginResponse login(LoginRequest request);
    
    User getCurrentUser();
    
    Long getCurrentUserId();
    
    String getCurrentRoleCode();
    
    PageResult<User> pageUsers(Integer page, Integer size, String keyword, Long roleId);
    
    void createUser(UserDTO dto);
    
    void updateUser(UserDTO dto);
    
    void deleteUser(Long id);
    
    void updatePassword(Long id, String oldPassword, String newPassword);
    
    void updateProfile(UserDTO dto);
}

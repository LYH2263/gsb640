package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.dto.LoginRequest;
import com.teaching.dto.LoginResponse;
import com.teaching.dto.PageResult;
import com.teaching.dto.UserDTO;
import com.teaching.entity.Role;
import com.teaching.entity.User;
import com.teaching.entity.UserRole;
import com.teaching.exception.BusinessException;
import com.teaching.mapper.RoleMapper;
import com.teaching.mapper.UserMapper;
import com.teaching.mapper.UserRoleMapper;
import com.teaching.security.LoginUser;
import com.teaching.service.UserService;
import com.teaching.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 用户服务实现
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = lambdaQuery()
                .eq(User::getUsername, request.getUsername())
                .eq(User::getStatus, 1)
                .one();
        
        if (user == null) {
            throw new BusinessException("用户不存在或已被禁用");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        
        Role role = roleMapper.selectByUserIdAndRoleCode(user.getId(), request.getRoleCode());
        if (role == null) {
            throw new BusinessException("该用户没有" + getRoleName(request.getRoleCode()) + "权限");
        }
        
        List<String> permissions = userMapper.selectPermissionsByUserId(user.getId());
        
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), request.getRoleCode());
        
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setAvatar(user.getAvatar());
        response.setRoleCode(role.getRoleCode());
        response.setRoleName(role.getRoleName());
        response.setPermissions(permissions);
        
        return response;
    }

    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return getById(loginUser.getUserId());
        }
        throw new BusinessException(401, "用户未登录");
    }

    @Override
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser.getUserId();
        }
        throw new BusinessException(401, "用户未登录");
    }

    @Override
    public String getCurrentRoleCode() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser.getRoleCode();
        }
        throw new BusinessException(401, "用户未登录");
    }

    @Override
    public PageResult<User> pageUsers(Integer page, Integer size, String keyword, Long roleId) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getPhone, keyword));
        }
        
        if (roleId != null) {
            List<Long> userIds = userRoleMapper.selectList(
                    new LambdaQueryWrapper<UserRole>().eq(UserRole::getRoleId, roleId))
                    .stream().map(UserRole::getUserId).toList();
            if (userIds.isEmpty()) {
                return new PageResult<>(List.of(), 0L, (long) page, (long) size);
            }
            wrapper.in(User::getId, userIds);
        }
        
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = page(pageParam, wrapper);
        
        result.getRecords().forEach(u -> u.setPassword(null));
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public void createUser(UserDTO dto) {
        if (lambdaQuery().eq(User::getUsername, dto.getUsername()).exists()) {
            throw new BusinessException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        save(user);
        
        if (dto.getRoleId() != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(dto.getRoleId());
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    @Transactional
    public void updateUser(UserDTO dto) {
        User user = getById(dto.getId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (!user.getUsername().equals(dto.getUsername()) && 
                lambdaQuery().eq(User::getUsername, dto.getUsername()).exists()) {
            throw new BusinessException("用户名已存在");
        }
        
        user.setUsername(dto.getUsername());
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());
        user.setStatus(dto.getStatus());
        updateById(user);
        
        if (dto.getRoleId() != null) {
            userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, user.getId()));
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(dto.getRoleId());
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        removeById(id);
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, id));
    }

    @Override
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);
    }

    @Override
    public void updateProfile(UserDTO dto) {
        Long userId = getCurrentUserId();
        User user = getById(userId);
        
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());
        updateById(user);
    }

    private String getRoleName(String roleCode) {
        return switch (roleCode) {
            case "student" -> "学生";
            case "teacher" -> "教师";
            case "admin" -> "管理员";
            default -> roleCode;
        };
    }
}

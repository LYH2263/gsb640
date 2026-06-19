package com.teaching.controller;

import com.teaching.dto.LoginRequest;
import com.teaching.dto.LoginResponse;
import com.teaching.dto.Result;
import com.teaching.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }

    @GetMapping("/info")
    public Result<LoginResponse> getUserInfo() {
        var user = userService.getCurrentUser();
        var roleCode = userService.getCurrentRoleCode();
        
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setAvatar(user.getAvatar());
        response.setRoleCode(roleCode);
        
        return Result.success(response);
    }
}

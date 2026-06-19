package com.teaching.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teaching.entity.User;
import com.teaching.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器 - 确保测试用户密码正确
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 更新所有测试用户的密码为 123456
        String encodedPassword = passwordEncoder.encode("123456");
        
        User updateUser = new User();
        updateUser.setPassword(encodedPassword);
        
        int updated = userMapper.update(updateUser, new LambdaQueryWrapper<User>()
                .in(User::getUsername, "admin", "teacher", "student"));
        
        log.info("已更新 {} 个测试用户的密码", updated);
    }
}

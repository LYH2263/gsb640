package com.teaching;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 高效教学管理平台启动类
 */
@SpringBootApplication
@MapperScan("com.teaching.mapper")
public class TeachingPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(TeachingPlatformApplication.class, args);
    }
}

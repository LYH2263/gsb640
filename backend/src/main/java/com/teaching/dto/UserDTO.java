package com.teaching.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户DTO
 */
@Data
public class UserDTO {
    private Long id;
    
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    private String password;
    
    @NotBlank(message = "真实姓名不能为空")
    private String realName;
    
    private String email;
    
    private String phone;
    
    private Integer gender;
    
    private Long roleId;
    
    private Integer status;
}

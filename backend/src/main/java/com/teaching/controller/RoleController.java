package com.teaching.controller;

import com.teaching.dto.Result;
import com.teaching.entity.Role;
import com.teaching.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色控制器
 */
@RestController
@RequestMapping("/api/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Role>> listRoles() {
        return Result.success(roleService.listAllRoles());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Role> getRole(@PathVariable Long id) {
        return Result.success(roleService.getById(id));
    }
}

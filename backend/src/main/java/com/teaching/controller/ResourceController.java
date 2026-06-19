package com.teaching.controller;

import com.teaching.dto.PageResult;
import com.teaching.dto.Result;
import com.teaching.entity.Resource;
import com.teaching.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 资源控制器
 */
@RestController
@RequestMapping("/api/resource")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService resourceService;

    @GetMapping("/page")
    public Result<PageResult<Resource>> pageResources(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) String type) {
        return Result.success(resourceService.pageResources(page, size, subjectId, type));
    }

    @GetMapping("/{id}")
    public Result<Resource> getResource(@PathVariable Long id) {
        return Result.success(resourceService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> createResource(@RequestBody Resource resource) {
        resourceService.createResource(resource);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> updateResource(@RequestBody Resource resource) {
        resourceService.updateResource(resource);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> deleteResource(@PathVariable Long id) {
        resourceService.deleteResource(id);
        return Result.success();
    }

    @PostMapping("/{id}/download")
    public Result<Void> incrementDownloadCount(@PathVariable Long id) {
        resourceService.incrementDownloadCount(id);
        return Result.success();
    }
}

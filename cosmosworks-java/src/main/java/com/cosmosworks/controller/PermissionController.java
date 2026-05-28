package com.cosmosworks.controller;

import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.common.vo.Result;
import com.cosmosworks.dto.permission.*;
import com.cosmosworks.service.PermissionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permission")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping("/list")
    public Result<PageResult<PermissionVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(permissionService.list(pageNum, pageSize));
    }

    @GetMapping("/tree")
    public Result<List<PermissionVO>> getMenuTree() {
        return Result.success(permissionService.getMenuTree());
    }

    @GetMapping("/userMenus")
    public Result<List<PermissionVO>> getUserMenus() {
        return Result.success(permissionService.getUserMenus());
    }

    @GetMapping("/{id}")
    public Result<PermissionVO> getById(@PathVariable Long id) {
        return Result.success(permissionService.getById(id));
    }

    @PostMapping("/create")
    public Result<?> create(@Valid @RequestBody PermissionCreateDTO dto) {
        permissionService.create(dto);
        return Result.success("创建成功");
    }

    @PostMapping("/update")
    public Result<?> update(@Valid @RequestBody PermissionUpdateDTO dto) {
        permissionService.update(dto);
        return Result.success("更新成功");
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        permissionService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/buttons")
    public Result<List<PermissionVO>> getButtons(@RequestParam Long parentId) {
        return Result.success(permissionService.getButtons(parentId));
    }
}
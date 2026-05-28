package com.cosmosworks.controller;

import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.common.vo.Result;
import com.cosmosworks.dto.permission.PermissionAssignDTO;
import com.cosmosworks.dto.role.RoleCreateDTO;
import com.cosmosworks.dto.role.RoleUpdateDTO;
import com.cosmosworks.dto.role.RoleVO;
import com.cosmosworks.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/role")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping("/list")
    public Result<PageResult<RoleVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) Integer status) {
        return Result.success(roleService.list(pageNum, pageSize, code, status));
    }

    @GetMapping("/{id}")
    public Result<RoleVO> getById(@PathVariable Long id) {
        return Result.success(roleService.getById(id));
    }

    @PostMapping("/create")
    public Result<?> create(@Valid @RequestBody RoleCreateDTO dto) {
        roleService.create(dto);
        return Result.success("创建成功");
    }

    @PostMapping("/update")
    public Result<?> update(@Valid @RequestBody RoleUpdateDTO dto) {
        roleService.update(dto);
        return Result.success("更新成功");
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        roleService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}/permissions")
    public Result<List<String>> getPermissions(@PathVariable Long id) {
        return Result.success(roleService.getPermissions(id));
    }

    @PostMapping("/assignPermissions")
    public Result<?> assignPermissions(@Valid @RequestBody PermissionAssignDTO dto) {
        roleService.assignPermissions(dto);
        return Result.success("权限分配成功");
    }
}
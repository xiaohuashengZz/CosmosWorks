package com.cosmosworks.controller;

import com.cosmosworks.common.vo.PageResult;
import com.cosmosworks.common.vo.Result;
import com.cosmosworks.dto.user.*;
import com.cosmosworks.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/list")
    public Result<PageResult<UserVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {
        return Result.success(userService.list(pageNum, pageSize, username, status));
    }

    @GetMapping("/{id}")
    public Result<UserVO> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    @PostMapping("/create")
    public Result<?> create(@Valid @RequestBody UserCreateDTO dto) {
        userService.create(dto);
        return Result.success("创建成功");
    }

    @PostMapping("/update")
    public Result<?> update(@Valid @RequestBody UserUpdateDTO dto) {
        userService.update(dto);
        return Result.success("更新成功");
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        userService.delete(id);
        return Result.success("删除成功");
    }

    @PostMapping("/resetPassword")
    public Result<?> resetPassword(@RequestParam Long id) {
        userService.resetPassword(id);
        return Result.success("密码已重置为123456");
    }

    @PostMapping("/updatePassword")
    public Result<?> updatePassword(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        userService.updatePassword(oldPassword, newPassword);
        return Result.success("密码修改成功");
    }

    @PostMapping("/updateAvatar")
    public Result<?> updateAvatar(@RequestBody Map<String, String> params) {
        userService.updateAvatar(params.get("avatar"));
        return Result.success("头像更新成功");
    }

    @PostMapping("/assignRoles")
    public Result<?> assignRoles(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        @SuppressWarnings("unchecked")
        List<Long> roleIds = (List<Long>) params.get("roleIds");
        userService.assignRoles(userId, roleIds);
        return Result.success("角色分配成功");
    }
}
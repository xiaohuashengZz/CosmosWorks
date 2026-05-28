package com.cosmosworks.controller;

import com.cosmosworks.common.vo.Result;
import com.cosmosworks.dto.user.UserLoginDTO;
import com.cosmosworks.dto.user.UserRegisterDTO;
import com.cosmosworks.security.PermissionService;
import com.cosmosworks.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final UserService userService;
    private final PermissionService permissionService;

    public LoginController(UserService userService, PermissionService permissionService) {
        this.userService = userService;
        this.permissionService = permissionService;
    }

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody UserLoginDTO dto, HttpServletRequest request) {
        var result = userService.login(dto);
        String userAgent = request.getHeader("User-Agent");
        permissionService.recordLoginSuccess(dto.getUsername(), getClientIp(request), userAgent);
        return Result.success(result);
    }

    @PostMapping("/logout")
    public Result<?> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token != null && token.startsWith("Bearer ")) {
            permissionService.addToBlacklist(token.substring(7));
        }
        return Result.success("退出成功");
    }

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody UserRegisterDTO dto) {
        userService.register(dto);
        return Result.success("注册成功");
    }

    @GetMapping("/currentUser")
    public Result<?> getCurrentUser() {
        return Result.success(userService.getCurrentUser());
    }

    @PostMapping("/refreshToken")
    public Result<?> refreshToken(@RequestHeader("Authorization") String token) {
        return Result.success("Token已刷新");
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
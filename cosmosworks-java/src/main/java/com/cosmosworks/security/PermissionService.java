package com.cosmosworks.security;

import com.cosmosworks.common.constant.CacheConstants;
import com.cosmosworks.common.util.IpUtil;
import com.cosmosworks.entity.LoginLog;
import com.cosmosworks.entity.User;
import com.cosmosworks.mapper.LoginLogMapper;
import com.cosmosworks.mapper.UserMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class PermissionService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final UserMapper userMapper;
    private final LoginLogMapper loginLogMapper;

    public PermissionService(RedisTemplate<String, Object> redisTemplate,
                             UserMapper userMapper,
                             LoginLogMapper loginLogMapper) {
        this.redisTemplate = redisTemplate;
        this.userMapper = userMapper;
        this.loginLogMapper = loginLogMapper;
    }

    public void recordLoginSuccess(String username, String ip, String userAgent) {
        User user = userMapper.selectByUsername(username);
        if (user != null) {
            user.setLastLoginTime(LocalDateTime.now());
            user.setLastLoginIp(ip);
            userMapper.updateById(user);

            LoginLog loginLog = new LoginLog();
            loginLog.setUserId(user.getId());
            loginLog.setUsername(username);
            loginLog.setIp(ip);
            loginLog.setLocation(IpUtil.getLocation(ip));
            loginLog.setBrowser(userAgent);
            loginLog.setStatus(1);
            loginLog.setMessage("登录成功");
            loginLogMapper.insert(loginLog);
        }
    }

    public void recordLoginFailure(String username, String ip, String userAgent, String message) {
        LoginLog loginLog = new LoginLog();
        loginLog.setUsername(username);
        loginLog.setIp(ip);
        loginLog.setLocation(IpUtil.getLocation(ip));
        loginLog.setBrowser(userAgent);
        loginLog.setStatus(0);
        loginLog.setMessage(message);
        loginLogMapper.insert(loginLog);
    }

    public void addToBlacklist(String token) {
        String key = CacheConstants.JWT_BLACKLIST + token;
        redisTemplate.opsForValue().set(key, "1", 7, TimeUnit.DAYS);
    }

    public boolean isBlacklisted(String token) {
        String key = CacheConstants.JWT_BLACKLIST + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User user) {
            User dbUser = userMapper.selectByUsername(user.getUsername());
            return dbUser != null ? dbUser.getId() : null;
        }
        return null;
    }
}
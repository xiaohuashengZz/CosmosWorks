package com.cosmosworks.langchain.memory;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Component
public class LongTermMemory {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String KEY_PREFIX = "memory:longterm:";
    private static final Duration EXPIRE_TIME = Duration.ofDays(30);

    public LongTermMemory(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void save(Long userId, Long agentId, String content) {
        String key = KEY_PREFIX + userId + ":" + agentId;
        redisTemplate.opsForList().rightPush(key, content);
        redisTemplate.expire(key, EXPIRE_TIME);
    }

    public List<String> get(Long userId, Long agentId) {
        String key = KEY_PREFIX + userId + ":" + agentId;
        List<Object> result = redisTemplate.opsForList().range(key, 0, -1);
        List<String> messages = new ArrayList<>();
        if (result != null) {
            for (Object obj : result) {
                messages.add(obj.toString());
            }
        }
        return messages;
    }

    public void clear(Long userId, Long agentId) {
        String key = KEY_PREFIX + userId + ":" + agentId;
        redisTemplate.delete(key);
    }

    public void clearAll(Long userId) {
        String pattern = KEY_PREFIX + userId + ":*";
        var keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
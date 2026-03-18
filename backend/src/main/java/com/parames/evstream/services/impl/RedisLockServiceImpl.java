package com.parames.evstream.services.impl;

import com.parames.evstream.services.RedisLockService;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisLockServiceImpl implements RedisLockService {

    private final StringRedisTemplate redisTemplate;

    @Override
    public boolean tryLock(String key, String value, Duration ttl) {

        Boolean success = redisTemplate
                .opsForValue()
                .setIfAbsent(key, value, ttl);

        return Boolean.TRUE.equals(success);
    }

    @Override
    public void unlock(String key, String value) {

        String currentValue = redisTemplate.opsForValue().get(key);

        if (value.equals(currentValue)) {
            redisTemplate.delete(key);
        }
    }
}
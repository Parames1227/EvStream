package com.parames.evstream.services;

import java.time.Duration;

public interface RedisLockService {
    boolean tryLock(String key, String value, Duration ttl);
    void unlock(String key, String value);
}

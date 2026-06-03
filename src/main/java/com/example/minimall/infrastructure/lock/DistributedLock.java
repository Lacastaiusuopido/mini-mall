package com.example.minimall.infrastructure.lock;

import java.time.Duration;
import java.util.Optional;

/**
 * 分布式锁的抽象接口。项目目前只有 Redis 实现
 */
public interface DistributedLock {

    Optional<LockToken> tryLock(String key, Duration ttl);

    void unlock(LockToken token);
}

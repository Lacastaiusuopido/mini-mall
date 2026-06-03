package com.example.minimall.infrastructure.lock;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * Redis 分布式锁实现
 */
@Component
public class RedisDistributedLock implements DistributedLock {

    private final StringRedisTemplate redisTemplate;
    private final RedisScript<Long> unlockScript;
    private final TokenGenerator tokenGenerator;

    public RedisDistributedLock(StringRedisTemplate redisTemplate, RedisScript<Long> unlockScript, TokenGenerator tokenGenerator) {
        this.redisTemplate = redisTemplate;
        this.unlockScript = unlockScript;
        this.tokenGenerator = tokenGenerator;
    }

    @Override
    public Optional<LockToken> tryLock(String key, Duration ttl) {
        String token = tokenGenerator.nextToken();
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(key, token, ttl);
        if (Boolean.TRUE.equals(locked)) {
            return Optional.of(new LockToken(key, token));
        }
        return Optional.empty();
    }

    @Override
    public void unlock(LockToken token) {
        // Lua 中先比较 value 再删除 key，避免请求 A 超时后误删请求 B 刚获得的锁
        redisTemplate.execute(unlockScript, List.of(token.key()), token.value());
    }
}

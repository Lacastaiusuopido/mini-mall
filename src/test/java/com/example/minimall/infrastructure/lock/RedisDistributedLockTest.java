package com.example.minimall.infrastructure.lock;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Redis 锁的单元测试。重点看 token 校验和 Lua 解锁逻辑
 */
class RedisDistributedLockTest {

    @Test
    void tryLockStoresRandomTokenWithNxAndTtlThenUnlocksByLua() {
        StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
        ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
        RedisScript<Long> unlockScript = mock(RedisScript.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("lock:order:1", "token-1", Duration.ofSeconds(3))).thenReturn(Boolean.TRUE);
        when(redisTemplate.execute(unlockScript, List.of("lock:order:1"), "token-1")).thenReturn(1L);

        RedisDistributedLock lock = new RedisDistributedLock(redisTemplate, unlockScript, () -> "token-1");

        Optional<LockToken> token = lock.tryLock("lock:order:1", Duration.ofSeconds(3));

        assertThat(token).contains(new LockToken("lock:order:1", "token-1"));

        lock.unlock(token.orElseThrow());

        verify(valueOperations).setIfAbsent("lock:order:1", "token-1", Duration.ofSeconds(3));
        verify(redisTemplate).execute(unlockScript, List.of("lock:order:1"), "token-1");
    }

    @Test
    void tryLockReturnsEmptyWhenKeyAlreadyExists() {
        StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
        ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
        RedisScript<Long> unlockScript = mock(RedisScript.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("lock:order:1", "token-1", Duration.ofSeconds(3))).thenReturn(Boolean.FALSE);

        RedisDistributedLock lock = new RedisDistributedLock(redisTemplate, unlockScript, () -> "token-1");

        Optional<LockToken> token = lock.tryLock("lock:order:1", Duration.ofSeconds(3));

        assertThat(token).isEmpty();
    }
}

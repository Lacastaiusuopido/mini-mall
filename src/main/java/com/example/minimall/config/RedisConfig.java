package com.example.minimall.config;

import com.example.minimall.infrastructure.lock.TokenGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;

import java.util.UUID;


@Configuration
public class RedisConfig {

    @Bean
    public RedisScript<Long> unlockScript() {
        String script = """
                if redis.call('get', KEYS[1]) == ARGV[1] then
                    return redis.call('del', KEYS[1])
                else
                    return 0
                end
                """;
        return new DefaultRedisScript<>(script, Long.class);
    }

    @Bean
    public TokenGenerator tokenGenerator() {
        return () -> UUID.randomUUID().toString();
    }
}

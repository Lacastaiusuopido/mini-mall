package com.example.minimall.module.product.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;


@Service
public class RedisProductCacheService implements ProductCacheService {

    private final StringRedisTemplate redisTemplate;


    public RedisProductCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void evictProductDetail(Long productId) {
        redisTemplate.delete("product:detail:" + productId);
    }
}

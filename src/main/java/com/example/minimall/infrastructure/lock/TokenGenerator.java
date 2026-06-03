package com.example.minimall.infrastructure.lock;

/**
 * 锁 token 生成器
 */
@FunctionalInterface
public interface TokenGenerator {

    String nextToken();
}

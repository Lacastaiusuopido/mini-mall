package com.example.minimall.infrastructure.lock;

/**
 * 锁令牌对象。释放锁时必须带着自己拿到的 token，避免误删别人刚抢到的锁。
 */
public record LockToken(String key, String value) {
}

package com.example.minimall.module.order.service;

/**
 * 订单号生成接口。真实项目应该要更关注唯一性和可追踪性，这里只是简单写法
 */
@FunctionalInterface
public interface OrderNumberGenerator {

    String generate(Long userId);
}

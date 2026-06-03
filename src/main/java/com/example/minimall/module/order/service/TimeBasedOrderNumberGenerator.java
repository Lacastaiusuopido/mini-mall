package com.example.minimall.module.order.service;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 基于时间的订单号生成器。只是简单生成订单号，达不到严格唯一。
 */
@Component
public class TimeBasedOrderNumberGenerator implements OrderNumberGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    @Override
    public String generate(Long userId) {
        return "ORD" + FORMATTER.format(LocalDateTime.now()) + userId + ThreadLocalRandom.current().nextInt(1000, 9999);
    }
}

package com.example.minimall.infrastructure.mq;

import java.math.BigDecimal;


public record OrderCreatedEvent(
        String orderNo,
        Long userId,
        Long productId,
        Integer quantity,
        BigDecimal totalAmount
) {
}

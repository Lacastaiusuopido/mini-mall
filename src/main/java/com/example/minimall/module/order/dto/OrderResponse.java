package com.example.minimall.module.order.dto;

import java.math.BigDecimal;


public record OrderResponse(String orderNo, BigDecimal totalAmount, Integer status) {
}

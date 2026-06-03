package com.example.minimall.module.product.dto;

import java.math.BigDecimal;

、
public record ProductListResponse(Long id, String name, BigDecimal price, Integer stock) {
}

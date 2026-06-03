package com.example.minimall.module.product.dto;

import java.math.BigDecimal;


public record ProductDetailResponse(Long id, String name, BigDecimal price, Integer stock) {
}

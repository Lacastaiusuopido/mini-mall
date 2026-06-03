package com.example.minimall.module.product.converter;

import com.example.minimall.infrastructure.persistence.entity.ProductEntity;
import com.example.minimall.module.product.dto.ProductDetailResponse;
import com.example.minimall.module.product.dto.ProductListResponse;
import org.springframework.stereotype.Component;


@Component
public class ProductConverter {

    public ProductListResponse toListResponse(ProductEntity product) {
        return new ProductListResponse(product.getId(), product.getName(), product.getPrice(), product.getStock());
    }

    public ProductDetailResponse toDetailResponse(ProductEntity product) {
        return new ProductDetailResponse(product.getId(), product.getName(), product.getPrice(), product.getStock());
    }
}

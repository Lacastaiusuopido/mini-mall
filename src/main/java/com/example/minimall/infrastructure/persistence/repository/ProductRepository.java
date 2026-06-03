package com.example.minimall.infrastructure.persistence.repository;

import com.example.minimall.infrastructure.persistence.entity.ProductEntity;

import java.util.List;
import java.util.Optional;

/**
 * 商品仓储接口。商品服务和下单服务都通过它访问商品数据
 */
public interface ProductRepository {

    default List<ProductEntity> findAvailableProducts() {
        throw new UnsupportedOperationException("findAvailableProducts is not implemented");
    }

    Optional<ProductEntity> findAvailableById(Long productId);

    boolean decreaseStock(Long productId, Integer quantity);
}

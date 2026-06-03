package com.example.minimall.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.minimall.infrastructure.persistence.entity.ProductEntity;
import com.example.minimall.infrastructure.persistence.mapper.ProductMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 商品仓储的 MyBatis 实现。业务层通过它读商品、扣库存
 */
@Repository
public class MybatisProductRepository implements ProductRepository {

    private static final int ENABLED = 1;
    private final ProductMapper productMapper;

    public MybatisProductRepository(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    @Override
    public List<ProductEntity> findAvailableProducts() {
        return productMapper.selectList(new LambdaQueryWrapper<ProductEntity>()
                .eq(ProductEntity::getStatus, ENABLED)
                .orderByDesc(ProductEntity::getCreatedAt));
    }

    @Override
    public Optional<ProductEntity> findAvailableById(Long productId) {
        return Optional.ofNullable(productMapper.selectOne(new LambdaQueryWrapper<ProductEntity>()
                .eq(ProductEntity::getId, productId)
                .eq(ProductEntity::getStatus, ENABLED)));
    }

    @Override
    public boolean decreaseStock(Long productId, Integer quantity) {
        return productMapper.decreaseStock(productId, quantity) == 1;
    }
}

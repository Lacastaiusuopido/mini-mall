package com.example.minimall.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.minimall.infrastructure.persistence.entity.OrderEntity;
import com.example.minimall.infrastructure.persistence.entity.OrderItemEntity;
import com.example.minimall.infrastructure.persistence.mapper.OrderItemMapper;
import com.example.minimall.infrastructure.persistence.mapper.OrderMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 订单仓储的 MyBatis 实现
 */
@Repository
public class MybatisOrderRepository implements OrderRepository {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    public MybatisOrderRepository(OrderMapper orderMapper, OrderItemMapper orderItemMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
    }

    @Override
    public void saveOrder(OrderEntity order) {
        orderMapper.insert(order);
    }

    @Override
    public void saveItem(OrderItemEntity item) {
        orderItemMapper.insert(item);
    }

    @Override
    public Optional<OrderEntity> findByOrderNo(String orderNo) {
        return Optional.ofNullable(orderMapper.selectOne(new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getOrderNo, orderNo)));
    }

    @Override
    public List<OrderEntity> findByUserId(Long userId) {
        return orderMapper.selectList(new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getUserId, userId)
                .orderByDesc(OrderEntity::getCreatedAt));
    }
}

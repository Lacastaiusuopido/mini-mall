package com.example.minimall.infrastructure.persistence.repository;

import com.example.minimall.infrastructure.persistence.entity.OrderEntity;
import com.example.minimall.infrastructure.persistence.entity.OrderItemEntity;

import java.util.List;
import java.util.Optional;

/**
 * 订单仓储接口。Service 依赖接口写业务流程，测试时也更容易替换成内存实现或 mock。
 */
public interface OrderRepository {

    void saveOrder(OrderEntity order);

    void saveItem(OrderItemEntity item);

    default Optional<OrderEntity> findByOrderNo(String orderNo) {
        throw new UnsupportedOperationException("findByOrderNo is not implemented");
    }

    default List<OrderEntity> findByUserId(Long userId) {
        throw new UnsupportedOperationException("findByUserId is not implemented");
    }
}

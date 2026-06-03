package com.example.minimall.module.order.service;

import com.example.minimall.common.api.ErrorCode;
import com.example.minimall.common.exception.BusinessException;
import com.example.minimall.infrastructure.lock.DistributedLock;
import com.example.minimall.infrastructure.lock.LockToken;
import com.example.minimall.infrastructure.mq.OrderCreatedEvent;
import com.example.minimall.infrastructure.mq.OrderEventPublisher;
import com.example.minimall.infrastructure.persistence.entity.OrderEntity;
import com.example.minimall.infrastructure.persistence.entity.OrderItemEntity;
import com.example.minimall.infrastructure.persistence.entity.ProductEntity;
import com.example.minimall.infrastructure.persistence.repository.OrderRepository;
import com.example.minimall.infrastructure.persistence.repository.ProductRepository;
import com.example.minimall.module.order.dto.CreateOrderRequest;
import com.example.minimall.module.order.dto.OrderResponse;
import com.example.minimall.module.product.service.ProductCacheService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单实现。包括锁、事务、扣库存、写订单和发消息等关键内容，是这个demo的核心部分。、
 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final int ORDER_CREATED = 1;

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final DistributedLock distributedLock;
    private final OrderEventPublisher orderEventPublisher;
    private final OrderNumberGenerator orderNumberGenerator;
    private final ProductCacheService productCacheService;

    public OrderServiceImpl(
            ProductRepository productRepository,
            OrderRepository orderRepository,
            DistributedLock distributedLock,
            OrderEventPublisher orderEventPublisher,
            OrderNumberGenerator orderNumberGenerator,
            ProductCacheService productCacheService
    ) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.distributedLock = distributedLock;
        this.orderEventPublisher = orderEventPublisher;
        this.orderNumberGenerator = orderNumberGenerator;
        this.productCacheService = productCacheService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        String lockKey = "lock:order:create:product:" + request.productId();
        LockToken token = distributedLock.tryLock(lockKey, Duration.ofSeconds(5))
                .orElseThrow(() -> new BusinessException(ErrorCode.LOCK_BUSY, "当前商品下单人数较多，请稍后再试"));
        try {
            return doCreateOrder(userId, request);
        } finally {
            distributedLock.unlock(token);
        }
    }

    private OrderResponse doCreateOrder(Long userId, CreateOrderRequest request) {
        ProductEntity product = productRepository.findAvailableById(request.productId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "商品不存在或已下架"));
        boolean decreased = productRepository.decreaseStock(request.productId(), request.quantity());
        if (!decreased) {
            throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH, "库存不足，无法创建订单");
        }

        String orderNo = orderNumberGenerator.generate(userId);
        BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(request.quantity()));
        LocalDateTime now = LocalDateTime.now();
        OrderEntity order = new OrderEntity();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus(ORDER_CREATED);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        OrderItemEntity item = new OrderItemEntity();
        item.setProductId(product.getId());
        item.setQuantity(request.quantity());
        item.setDealPrice(product.getPrice());
        item.setCreatedAt(now);

        // 事务边界覆盖库存扣减、订单、明细和事件发布前的数据准备；任一业务异常都会触发数据库回滚。
        orderRepository.saveOrder(order);
        item.setOrderId(order.getId());
        orderRepository.saveItem(item);
        productCacheService.evictProductDetail(product.getId());
        orderEventPublisher.publishOrderCreated(new OrderCreatedEvent(orderNo, userId, product.getId(), request.quantity(), totalAmount));
        return new OrderResponse(orderNo, totalAmount, ORDER_CREATED);
    }

    @Override
    public OrderResponse getOrder(String orderNo) {
        return orderRepository.findByOrderNo(orderNo)
                .map(this::toResponse)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "订单不存在"));
    }

    @Override
    public List<OrderResponse> listMyOrders(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    private OrderResponse toResponse(OrderEntity order) {
        return new OrderResponse(order.getOrderNo(), order.getTotalAmount(), order.getStatus());
    }
}

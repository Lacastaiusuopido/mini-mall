package com.example.minimall.module.order.service;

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
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 订单服务测试。测试下单成功、库存不足和回滚语义。
 */
class OrderServiceImplTest {

    @Test
    void createOrderLocksProductDecreasesStockSavesOrderAndPublishesEvent() {
        FakeProductRepository productRepository = new FakeProductRepository(5, true);
        FakeOrderRepository orderRepository = new FakeOrderRepository();
        FakeLock lock = new FakeLock(true);
        FakePublisher publisher = new FakePublisher();
        FakeProductCacheService productCacheService = new FakeProductCacheService();
        OrderServiceImpl service = new OrderServiceImpl(
                productRepository,
                orderRepository,
                lock,
                publisher,
                userId -> "ORD-10001",
                productCacheService
        );

        OrderResponse response = service.createOrder(10001L, new CreateOrderRequest(1L, 2));

        assertThat(response.orderNo()).isEqualTo("ORD-10001");
        assertThat(response.totalAmount()).isEqualByComparingTo("39.80");
        assertThat(productRepository.decreaseStockCalled).isTrue();
        assertThat(orderRepository.savedOrders).hasSize(1);
        assertThat(orderRepository.savedItems).hasSize(1);
        assertThat(publisher.events).hasSize(1);
        assertThat(publisher.events.get(0).orderNo()).isEqualTo("ORD-10001");
        assertThat(productCacheService.evictedProductIds).containsExactly(1L);
        assertThat(lock.unlockedTokens).containsExactly(new LockToken("lock:order:create:product:1", "token-1"));
    }

    @Test
    void createOrderRollsBackBusinessFlowWhenStockIsNotEnough() {
        FakeProductRepository productRepository = new FakeProductRepository(1, false);
        FakeOrderRepository orderRepository = new FakeOrderRepository();
        FakeLock lock = new FakeLock(true);
        FakePublisher publisher = new FakePublisher();
        FakeProductCacheService productCacheService = new FakeProductCacheService();
        OrderServiceImpl service = new OrderServiceImpl(
                productRepository,
                orderRepository,
                lock,
                publisher,
                userId -> "ORD-10001",
                productCacheService
        );

        assertThatThrownBy(() -> service.createOrder(10001L, new CreateOrderRequest(1L, 2)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("库存不足");

        assertThat(orderRepository.savedOrders).isEmpty();
        assertThat(orderRepository.savedItems).isEmpty();
        assertThat(publisher.events).isEmpty();
        assertThat(productCacheService.evictedProductIds).isEmpty();
        assertThat(lock.unlockedTokens).containsExactly(new LockToken("lock:order:create:product:1", "token-1"));
    }

    private static final class FakeProductRepository implements ProductRepository {
        private final ProductEntity product;
        private final boolean decreaseStockResult;
        private boolean decreaseStockCalled;

        private FakeProductRepository(int stock, boolean decreaseStockResult) {
            this.product = new ProductEntity();
            this.product.setId(1L);
            this.product.setName("企业级 Spring Boot 入门课");
            this.product.setPrice(new BigDecimal("19.90"));
            this.product.setStock(stock);
            this.product.setStatus(1);
            this.decreaseStockResult = decreaseStockResult;
        }

        @Override
        public Optional<ProductEntity> findAvailableById(Long productId) {
            return Optional.of(product);
        }

        @Override
        public boolean decreaseStock(Long productId, Integer quantity) {
            this.decreaseStockCalled = true;
            return decreaseStockResult;
        }
    }

    private static final class FakeOrderRepository implements OrderRepository {
        private final List<OrderEntity> savedOrders = new ArrayList<>();
        private final List<OrderItemEntity> savedItems = new ArrayList<>();

        @Override
        public void saveOrder(OrderEntity order) {
            order.setId(10L);
            savedOrders.add(order);
        }

        @Override
        public void saveItem(OrderItemEntity item) {
            savedItems.add(item);
        }
    }

    private static final class FakeLock implements DistributedLock {
        private final boolean locked;
        private final List<LockToken> unlockedTokens = new ArrayList<>();

        private FakeLock(boolean locked) {
            this.locked = locked;
        }

        @Override
        public Optional<LockToken> tryLock(String key, Duration ttl) {
            if (!locked) {
                return Optional.empty();
            }
            return Optional.of(new LockToken(key, "token-1"));
        }

        @Override
        public void unlock(LockToken token) {
            unlockedTokens.add(token);
        }
    }

    private static final class FakePublisher implements OrderEventPublisher {
        private final List<OrderCreatedEvent> events = new ArrayList<>();

        @Override
        public void publishOrderCreated(OrderCreatedEvent event) {
            events.add(event);
        }
    }

    private static final class FakeProductCacheService implements ProductCacheService {
        private final List<Long> evictedProductIds = new ArrayList<>();

        @Override
        public void evictProductDetail(Long productId) {
            evictedProductIds.add(productId);
        }
    }
}

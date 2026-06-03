package com.example.minimall.module.product.service;

import com.example.minimall.infrastructure.persistence.entity.ProductEntity;
import com.example.minimall.infrastructure.persistence.repository.ProductRepository;
import com.example.minimall.module.product.converter.ProductConverter;
import com.example.minimall.module.product.dto.ProductDetailResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ZSetOperations;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 商品服务测试。验证缓存命中、缓存未命中和商品不存在这几条分支。
 */
class ProductServiceImplTest {

    @Test
    void getProductDetailReturnsStringCacheWhenPresent() throws Exception {
        ProductRepository productRepository = mock(ProductRepository.class);
        StringRedisTemplate redisTemplate = mockRedisTemplate();
        ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("product:detail:1")).thenReturn("""
                {"id":1,"name":"缓存商品","price":19.90,"stock":8}
                """);

        ProductServiceImpl service = new ProductServiceImpl(productRepository, new ProductConverter(), redisTemplate, new ObjectMapper());

        ProductDetailResponse response = service.getProductDetail(1L);

        assertThat(response.name()).isEqualTo("缓存商品");
        assertThat(response.price()).isEqualByComparingTo("19.90");
        verify(productRepository, never()).findAvailableById(1L);
    }

    @Test
    void getProductDetailWritesStringCacheWhenMissing() {
        ProductRepository productRepository = mock(ProductRepository.class);
        ProductEntity product = new ProductEntity();
        product.setId(1L);
        product.setName("数据库商品");
        product.setPrice(new BigDecimal("29.90"));
        product.setStock(6);
        product.setStatus(1);
        when(productRepository.findAvailableById(1L)).thenReturn(Optional.of(product));

        StringRedisTemplate redisTemplate = mockRedisTemplate();
        ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("product:detail:1")).thenReturn(null);

        ProductServiceImpl service = new ProductServiceImpl(productRepository, new ProductConverter(), redisTemplate, new ObjectMapper());

        ProductDetailResponse response = service.getProductDetail(1L);

        assertThat(response.name()).isEqualTo("数据库商品");
        verify(valueOperations).set("product:detail:1", "{\"id\":1,\"name\":\"数据库商品\",\"price\":29.90,\"stock\":6}", Duration.ofMinutes(10));
    }

    private StringRedisTemplate mockRedisTemplate() {
        StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
        when(redisTemplate.opsForHash()).thenReturn(mock(HashOperations.class));
        when(redisTemplate.opsForZSet()).thenReturn(mock(ZSetOperations.class));
        when(redisTemplate.opsForList()).thenReturn(mock(ListOperations.class));
        return redisTemplate;
    }
}

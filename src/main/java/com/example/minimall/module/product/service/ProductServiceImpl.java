package com.example.minimall.module.product.service;

import com.example.minimall.common.api.ErrorCode;
import com.example.minimall.common.exception.BusinessException;
import com.example.minimall.infrastructure.persistence.repository.ProductRepository;
import com.example.minimall.module.product.converter.ProductConverter;
import com.example.minimall.module.product.dto.ProductDetailResponse;
import com.example.minimall.module.product.dto.ProductListResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * 商品服务。先查缓存后查库，并记录商品热度和最近访问。
 */
@Service
public class ProductServiceImpl implements ProductService {

    private static final Duration PRODUCT_DETAIL_CACHE_TTL = Duration.ofMinutes(10);

    private final ProductRepository productRepository;
    private final ProductConverter productConverter;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public ProductServiceImpl(
            ProductRepository productRepository,
            ProductConverter productConverter,
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper
    ) {
        this.productRepository = productRepository;
        this.productConverter = productConverter;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<ProductListResponse> listAvailableProducts() {
        return productRepository.findAvailableProducts().stream()
                .map(productConverter::toListResponse)
                .toList();
    }

    @Override
    public ProductDetailResponse getProductDetail(Long productId) {
        ProductDetailResponse cached = getCachedProductDetail(productId);
        if (cached != null) {
            recordProductVisit(productId, cached);
            return cached;
        }
        ProductDetailResponse response = productRepository.findAvailableById(productId)
                .map(productConverter::toDetailResponse)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "商品不存在或已下架"));
        cacheProductDetail(productId, response);
        recordProductVisit(productId, response);
        return response;
    }

    private ProductDetailResponse getCachedProductDetail(Long productId) {
        String json = redisTemplate.opsForValue().get(productDetailKey(productId));
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, ProductDetailResponse.class);
        } catch (JsonProcessingException ignored) {
            return null;
        }
    }

    private void cacheProductDetail(Long productId, ProductDetailResponse response) {
        try {
            redisTemplate.opsForValue().set(productDetailKey(productId), objectMapper.writeValueAsString(response), PRODUCT_DETAIL_CACHE_TTL);
        } catch (JsonProcessingException ignored) {
            // 缓存失败不影响主流程，商品详情仍以数据库结果为准。
        }
    }

    private String productDetailKey(Long productId) {
        return "product:detail:" + productId;
    }

    private void recordProductVisit(Long productId, ProductDetailResponse response) {
        String id = String.valueOf(productId);
        redisTemplate.opsForZSet().incrementScore("product:hot:zset", id, 1);
        redisTemplate.opsForHash().put("product:summary:hash", id, response.name());
        redisTemplate.opsForList().leftPush("product:recent:list", id);
    }
}

package com.example.minimall.module.product.service;

import com.example.minimall.module.product.dto.ProductDetailResponse;
import com.example.minimall.module.product.dto.ProductListResponse;

import java.util.List;


public interface ProductService {

    List<ProductListResponse> listAvailableProducts();

    ProductDetailResponse getProductDetail(Long productId);
}

package com.example.minimall.module.product.controller;

import com.example.minimall.common.api.ApiResponse;
import com.example.minimall.module.product.dto.ProductDetailResponse;
import com.example.minimall.module.product.dto.ProductListResponse;
import com.example.minimall.module.product.service.ProductService;
import com.example.minimall.support.aop.OperationLog;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@Validated
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @OperationLog("查询商品列表")
    @GetMapping
    public ApiResponse<List<ProductListResponse>> listProducts() {
        return ApiResponse.success(productService.listAvailableProducts());
    }

    @OperationLog("查询商品详情")
    @GetMapping("/{id}")
    public ApiResponse<ProductDetailResponse> getProduct(@PathVariable("id") @Positive Long id) {
        return ApiResponse.success(productService.getProductDetail(id));
    }
}

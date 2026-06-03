package com.example.minimall.module.order.controller;

import com.example.minimall.common.api.ApiResponse;
import com.example.minimall.common.user.UserContext;
import com.example.minimall.module.order.dto.CreateOrderRequest;
import com.example.minimall.module.order.dto.OrderResponse;
import com.example.minimall.module.order.service.OrderService;
import com.example.minimall.support.aop.NoRepeatSubmit;
import com.example.minimall.support.aop.OperationLog;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 订单接口入口。Controller 只负责接请求和取模拟用户
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @NoRepeatSubmit
    @OperationLog("创建订单")
    @PostMapping
    public ApiResponse<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.success(orderService.createOrder(UserContext.currentUserId(), request));
    }

    @OperationLog("查询订单详情")
    @GetMapping("/{orderNo}")
    public ApiResponse<OrderResponse> getOrder(@PathVariable String orderNo) {
        return ApiResponse.success(orderService.getOrder(orderNo));
    }

    @OperationLog("查询我的订单")
    @GetMapping("/my")
    public ApiResponse<List<OrderResponse>> listMyOrders() {
        return ApiResponse.success(orderService.listMyOrders(UserContext.currentUserId()));
    }
}

package com.example.minimall.module.order.service;

import com.example.minimall.module.order.dto.CreateOrderRequest;
import com.example.minimall.module.order.dto.OrderResponse;

import java.util.List;


public interface OrderService {

    OrderResponse createOrder(Long userId, CreateOrderRequest request);

    OrderResponse getOrder(String orderNo);

    List<OrderResponse> listMyOrders(Long userId);
}

package com.example.minimall.infrastructure.mq;


public interface OrderEventPublisher {

    void publishOrderCreated(OrderCreatedEvent event);
}

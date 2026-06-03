package com.example.minimall.infrastructure.mq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * 订单事件发布器。在MQ 没开启时只打日志，能在没MQ的时候先跑起来主流程
 */
@Primary
@Component
@ConditionalOnProperty(prefix = "app.rocketmq", name = "enabled", havingValue = "false", matchIfMissing = true)
public class LoggingOrderEventPublisher implements OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingOrderEventPublisher.class);

    @Override
    public void publishOrderCreated(OrderCreatedEvent event) {
        log.info("rocketmq disabled, skip publishing order event: {}", event);
    }
}

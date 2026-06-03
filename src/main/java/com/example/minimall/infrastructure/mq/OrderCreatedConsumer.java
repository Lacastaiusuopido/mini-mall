package com.example.minimall.infrastructure.mq;

import com.example.minimall.config.RocketMqProperties;
import com.example.minimall.infrastructure.persistence.entity.MqConsumeLogEntity;
import com.example.minimall.infrastructure.persistence.repository.MqConsumeLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.common.message.MessageExt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * 订单创建事件消费者。目前只记录消费日志
 */
@Component
@ConditionalOnProperty(prefix = "app.rocketmq", name = "enabled", havingValue = "true")
public class OrderCreatedConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedConsumer.class);
    private static final int CONSUME_SUCCESS = 1;

    private final RocketMqProperties properties;
    private final ObjectMapper objectMapper;

    private final MqConsumeLogRepository consumeLogRepository;
    private DefaultMQPushConsumer consumer;

    public OrderCreatedConsumer(
            RocketMqProperties properties,
            ObjectMapper objectMapper,
            MqConsumeLogRepository consumeLogRepository
    ) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.consumeLogRepository = consumeLogRepository;
    }

    @PostConstruct
    public void start() throws Exception {
        consumer = new DefaultMQPushConsumer(properties.getOrderCreatedConsumerGroup());
        consumer.setNamesrvAddr(properties.getNamesrvAddr());
        consumer.subscribe(properties.getOrderTopic(), properties.getOrderCreatedTag());
        consumer.registerMessageListener((MessageListenerConcurrently) (messages, context) -> {
            for (MessageExt message : messages) {
                if (!consume(message)) {
                    return ConsumeConcurrentlyStatus.RECONSUME_LATER;
                }
            }
            return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
        });
        consumer.start();
    }

    @PreDestroy
    public void shutdown() {
        if (consumer != null) {
            consumer.shutdown();
        }
    }

    private boolean consume(MessageExt message) {
        String messageKey = message.getKeys();
        try {
            if (consumeLogRepository.existsByMessageKeyAndConsumerGroup(messageKey, properties.getOrderCreatedConsumerGroup())) {
                return true;
            }
            String json = new String(message.getBody(), StandardCharsets.UTF_8);
            OrderCreatedEvent event = objectMapper.readValue(json, OrderCreatedEvent.class);
            MqConsumeLogEntity consumeLog = new MqConsumeLogEntity();
            consumeLog.setMessageKey(messageKey);
            consumeLog.setTopic(message.getTopic());
            consumeLog.setConsumerGroup(properties.getOrderCreatedConsumerGroup());
            consumeLog.setStatus(CONSUME_SUCCESS);
            consumeLog.setCreatedAt(LocalDateTime.now());
            consumeLog.setUpdatedAt(LocalDateTime.now());
            consumeLogRepository.save(consumeLog);
            // RocketMQ 默认至少投递一次，消费者必须按 message key 做幂等，不能假设消息只会来一次。
            log.info("consumed order event orderNo={} topic={} tag={}", event.orderNo(), message.getTopic(), message.getTags());
            return true;
        } catch (Exception exception) {
            log.warn("failed to consume order event messageKey={}", messageKey, exception);
            return false;
        }
    }
}

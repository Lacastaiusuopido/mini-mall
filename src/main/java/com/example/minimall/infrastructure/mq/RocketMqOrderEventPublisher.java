package com.example.minimall.infrastructure.mq;

import com.example.minimall.config.RocketMqProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * RocketMQ 订单事件发布器。发送失败暂时只记录日志，没做完整的补偿机制
 */
@Component
@ConditionalOnProperty(prefix = "app.rocketmq", name = "enabled", havingValue = "true")
public class RocketMqOrderEventPublisher implements OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RocketMqOrderEventPublisher.class);

    private final RocketMqProperties properties;
    private final ObjectMapper objectMapper;

    private DefaultMQProducer producer;

    public RocketMqOrderEventPublisher(RocketMqProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void start() throws Exception {
        producer = new DefaultMQProducer(properties.getProducerGroup());
        producer.setNamesrvAddr(properties.getNamesrvAddr());
        producer.start();
    }

    @PreDestroy
    public void shutdown() {
        if (producer != null) {
            producer.shutdown();
        }
    }

    @Override
    public void publishOrderCreated(OrderCreatedEvent event) {
        try {
            byte[] body = objectMapper.writeValueAsString(event).getBytes(StandardCharsets.UTF_8);
            Message message = new Message(properties.getOrderTopic(), properties.getOrderCreatedTag(), event.orderNo(), body);
            SendResult result = producer.send(message);
            log.info("sent order event orderNo={} messageId={} status={}", event.orderNo(), result.getMsgId(), result.getSendStatus());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("订单事件序列化失败", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("订单事件发送失败", exception);
        }
    }
}

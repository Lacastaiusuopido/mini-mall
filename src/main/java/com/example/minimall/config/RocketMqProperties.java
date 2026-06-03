package com.example.minimall.config;

import com.example.minimall.infrastructure.mq.MqConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "app.rocketmq")
public class RocketMqProperties {

    private boolean enabled;
    private String namesrvAddr = "127.0.0.1:9876";
    private String producerGroup = "mini-mall-order-producer-group";
    private String orderTopic = MqConstants.ORDER_EVENT_TOPIC;
    private String orderCreatedTag = MqConstants.ORDER_CREATED_TAG;
    private String orderCreatedConsumerGroup = MqConstants.ORDER_CREATED_CONSUMER_GROUP;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getNamesrvAddr() {
        return namesrvAddr;
    }

    public void setNamesrvAddr(String namesrvAddr) {
        this.namesrvAddr = namesrvAddr;
    }

    public String getProducerGroup() {
        return producerGroup;
    }

    public void setProducerGroup(String producerGroup) {
        this.producerGroup = producerGroup;
    }

    public String getOrderTopic() {
        return orderTopic;
    }

    public void setOrderTopic(String orderTopic) {
        this.orderTopic = orderTopic;
    }

    public String getOrderCreatedTag() {
        return orderCreatedTag;
    }

    public void setOrderCreatedTag(String orderCreatedTag) {
        this.orderCreatedTag = orderCreatedTag;
    }

    public String getOrderCreatedConsumerGroup() {
        return orderCreatedConsumerGroup;
    }

    public void setOrderCreatedConsumerGroup(String orderCreatedConsumerGroup) {
        this.orderCreatedConsumerGroup = orderCreatedConsumerGroup;
    }
}

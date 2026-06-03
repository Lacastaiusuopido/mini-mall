package com.example.minimall.infrastructure.mq;


public final class MqConstants {

    public static final String ORDER_EVENT_TOPIC = "ORDER_EVENT_TOPIC";
    public static final String ORDER_CREATED_TAG = "ORDER_CREATED";
    public static final String ORDER_CREATED_CONSUMER_GROUP = "order-created-consumer-group";

    private MqConstants() {
    }
}

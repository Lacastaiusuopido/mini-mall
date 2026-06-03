package com.example.minimall.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * RocketMQ 装配配置。MQ 可以按开关启停，可以只验证数据库和 Redis 时而不使用MQ
 */
@Configuration
@EnableConfigurationProperties(RocketMqProperties.class)
public class RocketMqConfig {
}

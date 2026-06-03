package com.example.minimall.infrastructure.persistence.repository;

import com.example.minimall.infrastructure.persistence.entity.MqConsumeLogEntity;

/**
 * MQ 消费日志仓储接口
 */
public interface MqConsumeLogRepository {

    boolean existsByMessageKeyAndConsumerGroup(String messageKey, String consumerGroup);

    void save(MqConsumeLogEntity entity);
}

package com.example.minimall.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.minimall.infrastructure.persistence.entity.MqConsumeLogEntity;
import com.example.minimall.infrastructure.persistence.mapper.MqConsumeLogMapper;
import org.springframework.stereotype.Repository;

/**
 * MQ 消费日志仓储的 MyBatis 实现。唯一索引用来挡住重复消息，也顺手处理幂等结果
 */
@Repository
public class MybatisMqConsumeLogRepository implements MqConsumeLogRepository {

    private final MqConsumeLogMapper mqConsumeLogMapper;

    public MybatisMqConsumeLogRepository(MqConsumeLogMapper mqConsumeLogMapper) {
        this.mqConsumeLogMapper = mqConsumeLogMapper;
    }

    @Override
    public boolean existsByMessageKeyAndConsumerGroup(String messageKey, String consumerGroup) {
        Long count = mqConsumeLogMapper.selectCount(new LambdaQueryWrapper<MqConsumeLogEntity>()
                .eq(MqConsumeLogEntity::getMessageKey, messageKey)
                .eq(MqConsumeLogEntity::getConsumerGroup, consumerGroup));
        return count != null && count > 0;
    }

    @Override
    public void save(MqConsumeLogEntity entity) {
        mqConsumeLogMapper.insert(entity);
    }
}

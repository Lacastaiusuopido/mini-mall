package com.example.minimall.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.minimall.infrastructure.persistence.entity.OrderItemEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单明细 Mapper。现在只有基础写入，留出来是为了让订单主表和明细表区分开
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItemEntity> {
}

package com.example.minimall.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.minimall.infrastructure.persistence.entity.ProductEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 商品 Mapper。扣库存时简单避免一下库存被扣成负数
 */
@Mapper
public interface ProductMapper extends BaseMapper<ProductEntity> {

    @Update("""
            UPDATE product
            SET stock = stock - #{quantity}, updated_at = NOW()
            WHERE id = #{productId}
              AND status = 1
              AND stock >= #{quantity}
            """)
    int decreaseStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}

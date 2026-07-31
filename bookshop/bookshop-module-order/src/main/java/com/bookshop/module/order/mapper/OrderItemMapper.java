package com.bookshop.module.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookshop.module.order.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {

    @org.apache.ibatis.annotations.Select(
            "SELECT * FROM t_order_item WHERE order_id = #{orderId} AND deleted = 0 ORDER BY id")
    List<OrderItem> listByOrder(@Param("orderId") Long orderId);
}

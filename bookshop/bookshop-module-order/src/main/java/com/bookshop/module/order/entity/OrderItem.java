package com.bookshop.module.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_order_item")
public class OrderItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_id")
    private Long orderId;
    @TableField("book_id")
    private Long bookId;
    @TableField("sku_id")
    private Long skuId;

    @TableField("book_title")
    private String bookTitle;
    @TableField("sku_binding")
    private String skuBinding;
    private String cover;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal amount;

    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableLogic
    private Integer deleted;
}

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
@TableName("t_order")
public class Order implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_no")
    private String orderNo;
    @TableField("user_id")
    private Long userId;

    @TableField("total_amount")
    private BigDecimal totalAmount;
    @TableField("pay_amount")
    private BigDecimal payAmount;
    private BigDecimal freight;

    @TableField("address_id")
    private Long addressId;
    @TableField("receiver_name")
    private String receiverName;
    @TableField("receiver_phone")
    private String receiverPhone;
    private String province;
    private String city;
    private String district;
    private String detail;
    private String status;
    @TableField("paid_at")
    private LocalDateTime paidAt;
    @TableField("shipped_at")
    private LocalDateTime shippedAt;
    @TableField("completed_at")
    private LocalDateTime completedAt;
    @TableField("closed_at")
    private LocalDateTime closedAt;
    @TableField("refund_reason")
    private String refundReason;
    private String carrier;
    @TableField("tracking_no")
    private String trackingNo;
    private String remark;
    @TableField("user_coupon_id")
    private Long userCouponId;
    @TableField("discount_amount")
    private BigDecimal discountAmount;
    @TableField("vip_discount")
    private BigDecimal vipDiscount;

    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}

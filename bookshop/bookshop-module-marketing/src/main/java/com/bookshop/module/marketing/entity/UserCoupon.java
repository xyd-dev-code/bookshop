package com.bookshop.module.marketing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_user_coupon")
public class UserCoupon implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("user_id")
    private Long userId;
    @TableField("coupon_id")
    private Long couponId;
    /** 0=未使用 1=已使用 2=过期 */
    private Integer status;
    @TableField("used_at")
    private LocalDateTime usedAt;
    @TableField("order_id")
    private Long orderId;
    @TableField("created_at")
    private LocalDateTime createdAt;
}

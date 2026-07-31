package com.bookshop.module.order.enums;

/** 订单状态机(简版)。 */
public enum OrderStatus {
    PENDING,    // 待付款
    PAID,       // 已支付(待发货)
    SHIPPED,    // 已发货
    COMPLETED,  // 已完成
    CANCELED,   // 已取消(超时 / 用户)
    REFUNDING,  // 退款中
    REFUNDED    // 已退款
}

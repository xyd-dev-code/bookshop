-- 阶段 5:订单物流 / 退款字段
ALTER TABLE t_order
    ADD COLUMN shipped_at     DATETIME        NULL          COMMENT '发货时间',
    ADD COLUMN completed_at   DATETIME        NULL          COMMENT '完成时间',
    ADD COLUMN refund_reason  VARCHAR(500)    NULL          COMMENT '退款原因',
    ADD COLUMN carrier        VARCHAR(50)     NULL          COMMENT '物流公司',
    ADD COLUMN tracking_no    VARCHAR(100)    NULL          COMMENT '物流单号',
    ADD COLUMN user_coupon_id BIGINT          NULL          COMMENT '优惠券实例 ID',
    ADD COLUMN discount_amount DECIMAL(10,2)  NULL          COMMENT '优惠金额',
    ADD COLUMN vip_discount   DECIMAL(10,2)   NULL          COMMENT 'VIP 折扣金额';

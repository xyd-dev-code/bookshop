-- 阶段 6:营销(优惠券/秒杀) + 支付
CREATE TABLE t_coupon (
    id           BIGINT          NOT NULL AUTO_INCREMENT,
    name         VARCHAR(100)    NOT NULL                  COMMENT '名称',
    type         VARCHAR(20)     NOT NULL                  COMMENT 'AMOUNT=满减 / PERCENT=折扣',
    `threshold`  DECIMAL(10,2)   NOT NULL DEFAULT 0        COMMENT '门槛',
    amount       DECIMAL(10,2)   NOT NULL DEFAULT 0        COMMENT '减额(type=AMOUNT) / 折扣率(type=PERCENT,如0.85)',
    total        INT             NOT NULL DEFAULT 0        COMMENT '总发行量',
    remaining    INT             NOT NULL DEFAULT 0        COMMENT '剩余可领',
    vip_level    INT             NOT NULL DEFAULT 0        COMMENT '0=不限 1=银卡 2=金卡 3=钻石',
    start_at     DATETIME        NOT NULL,
    end_at       DATETIME        NOT NULL,
    created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted      INT             NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券';

CREATE TABLE t_user_coupon (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL,
    coupon_id   BIGINT      NOT NULL,
    status      INT         NOT NULL DEFAULT 0          COMMENT '0=未使用 1=已使用 2=过期',
    used_at     DATETIME    NULL,
    order_id    BIGINT      NULL,
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_coupon (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券';

CREATE TABLE t_flash_sale (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    book_id       BIGINT          NOT NULL,
    sku_id        BIGINT          NOT NULL,
    flash_price   DECIMAL(10,2)   NOT NULL,
    flash_stock   INT             NOT NULL,
    sold          INT             NOT NULL DEFAULT 0,
    start_at      DATETIME        NOT NULL,
    end_at        DATETIME        NOT NULL,
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_flash_window (start_at, end_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动';

CREATE TABLE t_payment (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    order_id      BIGINT          NOT NULL,
    user_id       BIGINT          NOT NULL,
    method        VARCHAR(20)     NOT NULL                  COMMENT 'ALIPAY / WECHAT',
    amount        DECIMAL(10,2)   NOT NULL,
    status        INT             NOT NULL DEFAULT 0          COMMENT '0=待支付 1=已支付 2=已退款',
    trade_no      VARCHAR(100)    NULL,
    paid_at       DATETIME        NULL,
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_payment_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付流水';

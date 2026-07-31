-- =========================================================================
-- V6__cart_and_order.sql
-- 购物车(snapshot 在 Redis,这里仅留兜底表)+ 订单主表/明细/状态日志
-- =========================================================================

CREATE TABLE t_cart (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    user_id         BIGINT       NOT NULL,
    sku_id          BIGINT       NOT NULL,
    quantity        INT          NOT NULL DEFAULT 1,
    is_checked      TINYINT      NOT NULL DEFAULT 1,
    created_at      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    deleted         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_sku (user_id, sku_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车(Redis 兜底)';

CREATE TABLE t_order (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    order_no        VARCHAR(32)   NOT NULL                          COMMENT '业务订单号',
    user_id         BIGINT        NOT NULL,
    total_amount    DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    pay_amount      DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    freight         DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    address_id      BIGINT        NULL,
    receiver_name   VARCHAR(64)   NOT NULL DEFAULT '',
    receiver_phone  VARCHAR(32)   NOT NULL DEFAULT '',
    province        VARCHAR(32)   NOT NULL DEFAULT '',
    city            VARCHAR(32)   NOT NULL DEFAULT '',
    district        VARCHAR(32)   NOT NULL DEFAULT '',
    detail          VARCHAR(255)  NOT NULL DEFAULT '',
    status          VARCHAR(16)   NOT NULL DEFAULT 'PENDING'         COMMENT 'PENDING / PAID / SHIPPED / COMPLETED / CANCELED / REFUNDING / REFUNDED',
    paid_at         DATETIME(3)   NULL,
    closed_at       DATETIME(3)   NULL,
    remark          VARCHAR(255)  NOT NULL DEFAULT '',
    created_at      DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at      DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    deleted         TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no, deleted),
    KEY idx_user_status (user_id, status, deleted),
    KEY idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单主表';

CREATE TABLE t_order_item (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    order_id        BIGINT        NOT NULL,
    book_id         BIGINT        NOT NULL,
    sku_id          BIGINT        NOT NULL,
    book_title      VARCHAR(255)  NOT NULL,
    sku_binding     VARCHAR(32)   NOT NULL DEFAULT '',
    cover           VARCHAR(255)  NOT NULL DEFAULT '',
    price           DECIMAL(12,2) NOT NULL,
    quantity        INT           NOT NULL,
    amount          DECIMAL(12,2) NOT NULL,
    created_at      DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    deleted         TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_order (order_id, deleted),
    KEY idx_book (book_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细';

CREATE TABLE t_order_log (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    order_id        BIGINT        NOT NULL,
    from_status     VARCHAR(16)   NOT NULL DEFAULT '',
    to_status       VARCHAR(16)   NOT NULL,
    operator        VARCHAR(32)   NOT NULL DEFAULT 'system',
    memo            VARCHAR(255)  NOT NULL DEFAULT '',
    created_at      DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    KEY idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单状态流转日志';

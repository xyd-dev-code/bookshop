-- =========================================================================
-- V4__book.sql
-- 图书主表、SKU 表、图组、分类树
-- =========================================================================

CREATE TABLE t_category (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    parent_id       BIGINT       NOT NULL DEFAULT 0                COMMENT '0=顶级',
    name            VARCHAR(64)  NOT NULL,
    sort            INT          NOT NULL DEFAULT 0,
    icon            VARCHAR(255) NOT NULL DEFAULT '',
    created_at      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    deleted         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_parent (parent_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书分类';

CREATE TABLE t_book (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    isbn              VARCHAR(20)  NOT NULL DEFAULT ''               COMMENT '13 位 ISBN',
    title             VARCHAR(255) NOT NULL                          COMMENT '书名',
    authors           VARCHAR(255) NOT NULL DEFAULT ''               COMMENT '作者,多作者逗号分隔',
    publisher         VARCHAR(128) NOT NULL DEFAULT ''               COMMENT '出版社',
    pub_date          DATE         NULL                              COMMENT '出版日期',
    category_id       BIGINT       NOT NULL DEFAULT 0,
    cover             VARCHAR(255) NOT NULL DEFAULT ''               COMMENT '封面图',
    description       TEXT         NULL                              COMMENT '简介',
    catalog           TEXT         NULL                              COMMENT '目录(预览)',
    rating            DECIMAL(3,2) NOT NULL DEFAULT 5.00              COMMENT '平均评分',
    sales             BIGINT       NOT NULL DEFAULT 0                COMMENT '销量',
    stock_total       BIGINT       NOT NULL DEFAULT 0                COMMENT '冗余字段,聚合所有 SKU.stock_num',
    status            TINYINT      NOT NULL DEFAULT 1                COMMENT '1=上架 0=下架',
    created_at        DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at        DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    deleted           TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_isbn (isbn, deleted),
    KEY idx_category (category_id, status, deleted),
    KEY idx_sales (sales)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书主表';

CREATE TABLE t_book_sku (
    id              BIGINT         NOT NULL AUTO_INCREMENT,
    book_id         BIGINT         NOT NULL,
    binding         VARCHAR(32)    NOT NULL DEFAULT '平装'           COMMENT '平装/精装/电子书',
    price           DECIMAL(10,2)  NOT NULL DEFAULT 0.00             COMMENT '售价',
    original_price  DECIMAL(10,2)  NOT NULL DEFAULT 0.00             COMMENT '定价(划线价)',
    stock_num       INT            NOT NULL DEFAULT 0                COMMENT '库存',
    sales           INT            NOT NULL DEFAULT 0,
    created_at      DATETIME(3)    NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at      DATETIME(3)    NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    deleted         TINYINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_book (book_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书 SKU(版式/价格/库存)';

CREATE TABLE t_book_image (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    book_id         BIGINT       NOT NULL,
    url             VARCHAR(255) NOT NULL,
    sort            INT          NOT NULL DEFAULT 0,
    created_at      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    deleted         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_book (book_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书图片(详情轮播)';

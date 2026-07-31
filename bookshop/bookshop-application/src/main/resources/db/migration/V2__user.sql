-- =========================================================================
-- V2__user.sql
-- 用户主表 + 收货地址表
-- =========================================================================

CREATE TABLE t_user (
    id                BIGINT       NOT NULL AUTO_INCREMENT          COMMENT '主键',
    email             VARCHAR(120) NOT NULL                          COMMENT '登录邮箱(唯一)',
    password_hash     VARCHAR(120) NOT NULL                          COMMENT 'BCrypt 哈希',
    nickname          VARCHAR(64)  NOT NULL DEFAULT ''               COMMENT '昵称',
    avatar            VARCHAR(255) NOT NULL DEFAULT ''               COMMENT '头像 URL',
    phone             VARCHAR(32)  NOT NULL DEFAULT ''               COMMENT '手机号(可选,预留)',
    vip_level         TINYINT      NOT NULL DEFAULT 0                COMMENT '0=普通, 1=银卡, 2=金卡, 3=钻石',
    points            INT          NOT NULL DEFAULT 0                COMMENT '积分余额',
    status            TINYINT      NOT NULL DEFAULT 1                COMMENT '1=正常 0=禁用',
    last_login_at     DATETIME(3)  NULL                              COMMENT '最近登录',
    created_at        DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at        DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    deleted           TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_email (email, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户主表';

CREATE TABLE t_user_address (
    id              BIGINT       NOT NULL AUTO_INCREMENT          COMMENT '主键',
    user_id         BIGINT       NOT NULL                          COMMENT 't_user.id',
    receiver_name   VARCHAR(64)  NOT NULL                          COMMENT '收件人',
    receiver_phone  VARCHAR(32)  NOT NULL                          COMMENT '收件手机',
    province        VARCHAR(32)  NOT NULL                          COMMENT '省',
    city            VARCHAR(32)  NOT NULL                          COMMENT '市',
    district        VARCHAR(32)  NOT NULL                          COMMENT '区/县',
    detail          VARCHAR(255) NOT NULL                          COMMENT '详细地址',
    is_default      TINYINT      NOT NULL DEFAULT 0                COMMENT '1=默认地址',
    created_at      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    deleted         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_user (user_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户收货地址';

-- 阶段 2 初始管理员账号
-- 密码: admin123 (BCrypt 哈希,strength=10)
-- 课程设计阶段手动生成,可直接 INSERT
INSERT INTO t_user(email, password_hash, nickname, vip_level, status)
VALUES ('[email protected]', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'admin', 3, 1)
ON DUPLICATE KEY UPDATE deleted = 0;

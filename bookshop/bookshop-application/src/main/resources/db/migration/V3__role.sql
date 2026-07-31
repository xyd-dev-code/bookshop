-- =========================================================================
-- V3__role.sql
-- 角色 + 用户-角色关联表
-- =========================================================================

CREATE TABLE t_role (
    id              BIGINT       NOT NULL AUTO_INCREMENT          COMMENT '主键',
    code            VARCHAR(32)  NOT NULL                          COMMENT '角色编码:ROLE_USER / ROLE_ADMIN',
    name            VARCHAR(64)  NOT NULL                          COMMENT '角色名称',
    created_at      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    deleted         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

CREATE TABLE t_user_role (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    user_id         BIGINT       NOT NULL,
    role_id         BIGINT       NOT NULL,
    created_at      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_role (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户-角色关联';

INSERT INTO t_role(code, name) VALUES ('ROLE_USER', '普通用户'), ('ROLE_ADMIN', '管理员');

INSERT INTO t_user_role(user_id, role_id)
SELECT u.id, r.id
FROM t_user u, t_role r
WHERE u.email = '[email protected]'
  AND r.code IN ('ROLE_USER','ROLE_ADMIN')
ON DUPLICATE KEY UPDATE user_id = user_id;

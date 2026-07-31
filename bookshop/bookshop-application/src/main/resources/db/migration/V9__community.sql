-- 阶段 7:社区(书评/问答/书单)
CREATE TABLE t_review (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    user_id     BIGINT          NOT NULL,
    book_id     BIGINT          NOT NULL,
    rating      INT             NOT NULL DEFAULT 5          COMMENT '1-5',
    content     TEXT            NULL,
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     INT             NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_review_book (book_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书评';

CREATE TABLE t_qa (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    user_id     BIGINT          NOT NULL,
    book_id     BIGINT          NULL,
    title       VARCHAR(200)    NOT NULL,
    content     TEXT            NOT NULL,
    answer      TEXT            NULL,
    answered_by BIGINT          NULL,
    answered_at DATETIME        NULL,
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     INT             NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问答';

CREATE TABLE t_book_list (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    user_id     BIGINT          NOT NULL,
    title       VARCHAR(200)    NOT NULL,
    description VARCHAR(500)    NULL,
    books       VARCHAR(2000)   NOT NULL                COMMENT '逗号分隔 bookId',
    is_public   INT             NOT NULL DEFAULT 1,
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     INT             NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书单';

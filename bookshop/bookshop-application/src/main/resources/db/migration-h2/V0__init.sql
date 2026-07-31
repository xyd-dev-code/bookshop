-- H2 兼容的 schema (合并 V0..V9)
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(120),
    password_hash VARCHAR(200),
    nickname VARCHAR(50),
    avatar VARCHAR(255),
    phone VARCHAR(20),
    vip_level INT DEFAULT 0,
    points INT DEFAULT 0,
    status INT DEFAULT 1,
    last_login_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);
CREATE TABLE IF NOT EXISTS t_user_address (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    receiver_name VARCHAR(50),
    receiver_phone VARCHAR(20),
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    detail VARCHAR(200),
    is_default INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);
CREATE TABLE IF NOT EXISTS t_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50),
    name VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS t_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL
);
CREATE TABLE IF NOT EXISTS t_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(50),
    sort INT DEFAULT 0,
    icon VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);
CREATE TABLE IF NOT EXISTS t_book (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(50),
    title VARCHAR(200),
    authors VARCHAR(200),
    publisher VARCHAR(200),
    pub_date VARCHAR(50),
    cover VARCHAR(500),
    description CLOB,
    catalog CLOB,
    category_id BIGINT,
    rating DECIMAL(3,2) DEFAULT 5.0,
    sales INT DEFAULT 0,
    stock_total INT DEFAULT 0,
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);
CREATE TABLE IF NOT EXISTS t_book_sku (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL,
    binding VARCHAR(50),
    price DECIMAL(10,2),
    original_price DECIMAL(10,2),
    stock_num INT DEFAULT 0,
    sales INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);
CREATE TABLE IF NOT EXISTS t_book_image (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL,
    url VARCHAR(500),
    sort INT DEFAULT 0
);
CREATE TABLE IF NOT EXISTS t_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(64),
    user_id BIGINT NOT NULL,
    total_amount DECIMAL(10,2),
    pay_amount DECIMAL(10,2),
    freight DECIMAL(10,2) DEFAULT 0,
    address_id BIGINT,
    receiver_name VARCHAR(50),
    receiver_phone VARCHAR(20),
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    detail VARCHAR(200),
    status VARCHAR(20) DEFAULT 'PENDING',
    paid_at TIMESTAMP,
    shipped_at TIMESTAMP,
    completed_at TIMESTAMP,
    closed_at TIMESTAMP,
    refund_reason VARCHAR(500),
    carrier VARCHAR(50),
    tracking_no VARCHAR(100),
    remark VARCHAR(500),
    user_coupon_id BIGINT,
    discount_amount DECIMAL(10,2),
    vip_discount DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);
CREATE TABLE IF NOT EXISTS t_order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    book_id BIGINT,
    sku_id BIGINT,
    book_title VARCHAR(200),
    sku_binding VARCHAR(50),
    cover VARCHAR(500),
    price DECIMAL(10,2),
    quantity INT,
    amount DECIMAL(10,2)
);
CREATE TABLE IF NOT EXISTS t_order_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    from_status VARCHAR(20),
    to_status VARCHAR(20),
    operator VARCHAR(50),
    memo VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS t_coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    type VARCHAR(20),
    threshold DECIMAL(10,2) DEFAULT 0,
    amount DECIMAL(10,2) DEFAULT 0,
    discount DECIMAL(10,2) DEFAULT 0,
    total INT DEFAULT 0,
    remaining INT DEFAULT 0,
    vip_level INT DEFAULT 0,
    start_at TIMESTAMP,
    end_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);
CREATE TABLE IF NOT EXISTS t_user_coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    coupon_id BIGINT NOT NULL,
    status INT DEFAULT 0,
    used_at TIMESTAMP,
    order_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS t_flash_sale (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL,
    sku_id BIGINT NOT NULL,
    flash_price DECIMAL(10,2),
    flash_stock INT,
    sold INT DEFAULT 0,
    start_at TIMESTAMP,
    end_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS t_payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    method VARCHAR(20),
    amount DECIMAL(10,2),
    status INT DEFAULT 0,
    trade_no VARCHAR(100),
    paid_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS t_review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    rating INT DEFAULT 5,
    content CLOB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);
CREATE TABLE IF NOT EXISTS t_qa (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    book_id BIGINT,
    title VARCHAR(200),
    content CLOB,
    answer CLOB,
    answered_by BIGINT,
    answered_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);
CREATE TABLE IF NOT EXISTS t_book_list (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200),
    description VARCHAR(500),
    books VARCHAR(2000),
    is_public INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- Seed 分类
INSERT INTO t_category(id, parent_id, name, sort) VALUES
(1, 0, '文学', 1),
(2, 0, '科技', 2),
(3, 0, '教育', 3),
(11, 1, '小说', 1),
(12, 1, '散文', 2),
(21, 2, '编程', 1),
(22, 2, '计算机', 2);

-- Seed 图书 (使用 H2 兼容的转义)
INSERT INTO t_book(id, isbn, title, authors, publisher, pub_date, cover, description, category_id, rating, sales, status) VALUES
(1, '9787000001', '活着', '余华', '作家出版社', '2012-08-01', '', '一部讲述农村老人一生的悲剧小说', 11, 4.8, 1200, 1),
(2, '9787000002', 'Java 编程思想', 'Bruce Eckel', '机械工业出版社', '2007-06-01', '', 'Java 入门经典教材', 21, 4.6, 880, 1),
(3, '9787000003', '深入理解 Java 虚拟机', '周志明', '机械工业出版社', '2020-12-01', '', 'JVM 进阶必读', 21, 4.9, 560, 1);

INSERT INTO t_book_sku(id, book_id, binding, price, original_price, stock_num, sales) VALUES
(1, 1, '平装', 28.00, 36.00, 100, 1200),
(2, 1, '精装', 45.00, 56.00, 50, 200),
(3, 2, '平装', 108.00, 138.00, 30, 880),
(4, 3, '平装', 129.00, 159.00, 20, 560);

-- Seed admin
INSERT INTO t_user(id, email, password_hash, nickname, vip_level, points, status) VALUES
(1, 'admin@bookshop.com', '$2a$10$abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJK', '管理员', 3, 9999, 1);

INSERT INTO t_role(id, code, name) VALUES
(1, 'ROLE_USER', '用户'),
(2, 'ROLE_ADMIN', '管理员');

INSERT INTO t_user_role(user_id, role_id) VALUES (1, 2);
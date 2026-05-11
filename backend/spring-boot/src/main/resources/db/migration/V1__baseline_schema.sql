-- ─────────────────────────────────────────────
-- V1 Baseline Schema — orderdb
-- Flyway managed — DO NOT edit manually after deployment
-- ─────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS user (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(255) NOT NULL,
    mail     VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS customer (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(255) NOT NULL,
    phone   VARCHAR(20),
    mail    VARCHAR(255),
    address VARCHAR(500),
    type    ENUM('PERSON', 'COMPANY') NOT NULL DEFAULT 'PERSON'
);

CREATE TABLE IF NOT EXISTS product (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(255) NOT NULL,
    code  VARCHAR(100) NOT NULL UNIQUE,
    price INT          NOT NULL DEFAULT 0,
    stock INT          NOT NULL DEFAULT 0
);

-- NOTE: `order` is a reserved SQL keyword — must be backtick-escaped
CREATE TABLE IF NOT EXISTS `order` (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    customer_id    INT          NOT NULL,
    total_price    INT          NOT NULL DEFAULT 0,
    total_quantity INT          NOT NULL DEFAULT 0,
    date           DATE         NOT NULL,
    note           VARCHAR(500),
    FOREIGN KEY (customer_id) REFERENCES customer (id)
);

CREATE TABLE IF NOT EXISTS basket (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    FOREIGN KEY (product_id) REFERENCES product (id)
);

CREATE TABLE IF NOT EXISTS cart (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT  NOT NULL,
    product_id  INT  NOT NULL,
    order_id    INT,
    price       INT  NOT NULL DEFAULT 0,
    date        DATE NOT NULL,
    note        VARCHAR(500),
    FOREIGN KEY (customer_id) REFERENCES customer (id),
    FOREIGN KEY (product_id)  REFERENCES product (id),
    FOREIGN KEY (order_id)    REFERENCES `order` (id)
);

-- V14 — Create voucher table

CREATE TABLE voucher (
    id                    INT AUTO_INCREMENT PRIMARY KEY,
    code                  VARCHAR(100) NOT NULL UNIQUE,
    type                  VARCHAR(20)  NOT NULL,
    status                VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    valid_from            DATE,
    valid_until           DATE,
    discount_type         VARCHAR(20),
    discount_value        INT,
    free_product_id       INT,
    free_variant_id       INT,
    free_product_quantity INT
);

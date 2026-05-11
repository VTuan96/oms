-- V15 — Create voucher_application table
-- Snapshot columns are immutable after insert (enforced at application layer)
-- basket_item_id and cart_id are nullable FKs (SET NULL on parent delete)

CREATE TABLE voucher_application (
    id                    INT AUTO_INCREMENT PRIMARY KEY,
    voucher_code          VARCHAR(100) NOT NULL,
    voucher_type          VARCHAR(20)  NOT NULL,
    discount_type         VARCHAR(20),
    discount_value        INT,
    discount_amount       INT,
    free_product_id       INT,
    free_variant_id       INT,
    free_product_quantity INT,
    applied_at            DATETIME     NOT NULL,
    reversed_at           DATETIME,
    basket_item_id        INT,
    cart_id               INT,
    CONSTRAINT fk_va_basket FOREIGN KEY (basket_item_id) REFERENCES basket(id) ON DELETE SET NULL,
    CONSTRAINT fk_va_cart   FOREIGN KEY (cart_id)        REFERENCES cart(id)   ON DELETE SET NULL
);

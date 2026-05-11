-- V17 — Extend cart table with voucher_application FK

ALTER TABLE cart
    ADD COLUMN voucher_application_id INT UNIQUE,
    ADD CONSTRAINT fk_cart_va FOREIGN KEY (voucher_application_id) REFERENCES voucher_application(id) ON DELETE SET NULL;

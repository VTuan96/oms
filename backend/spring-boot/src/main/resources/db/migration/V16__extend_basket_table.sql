-- V16 — Extend basket table with quantity, price, and voucher_application FK

ALTER TABLE basket
    ADD COLUMN quantity               INT NOT NULL DEFAULT 1,
    ADD COLUMN price                  INT NOT NULL DEFAULT 0,
    ADD COLUMN voucher_application_id INT UNIQUE,
    ADD CONSTRAINT fk_basket_va FOREIGN KEY (voucher_application_id) REFERENCES voucher_application(id) ON DELETE SET NULL;

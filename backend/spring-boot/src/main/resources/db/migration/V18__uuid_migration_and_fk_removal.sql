-- ─────────────────────────────────────────────────────────────────────────────
-- V18 — UUID Migration and FK Removal
--
-- Migrates all PK columns from INT AUTO_INCREMENT to VARCHAR(36) (UUID format)
-- and removes all database-level FK constraints. Referential integrity is
-- enforced at the application/service layer going forward.
--
-- Uses IF EXISTS syntax (MySQL 8.0+) to safely drop FKs that may or may not
-- exist depending on which prior migrations were applied.
-- ─────────────────────────────────────────────────────────────────────────────

-- ─── Step 0: Disable FK checks ───────────────────────────────────────────────

SET FOREIGN_KEY_CHECKS = 0;

-- ─── Step 1: Drop all FK constraints (IF EXISTS — safe on any schema state) ──

-- Auto-named from V1 (MySQL assigns {table}_ibfk_{n} in definition order)
ALTER TABLE `order`          DROP FOREIGN KEY IF EXISTS order_ibfk_1;
ALTER TABLE basket           DROP FOREIGN KEY IF EXISTS basket_ibfk_1;
ALTER TABLE cart             DROP FOREIGN KEY IF EXISTS cart_ibfk_1;
ALTER TABLE cart             DROP FOREIGN KEY IF EXISTS cart_ibfk_2;
ALTER TABLE cart             DROP FOREIGN KEY IF EXISTS cart_ibfk_3;

-- Auto-named from V9
ALTER TABLE product_variant  DROP FOREIGN KEY IF EXISTS product_variant_ibfk_1;

-- Named from V10
ALTER TABLE basket           DROP FOREIGN KEY IF EXISTS fk_basket_variant;
ALTER TABLE cart             DROP FOREIGN KEY IF EXISTS fk_cart_variant;

-- Named from V11
ALTER TABLE inventory_row    DROP FOREIGN KEY IF EXISTS fk_inv_row_record;

-- Named from V15
ALTER TABLE voucher_application DROP FOREIGN KEY IF EXISTS fk_va_basket;
ALTER TABLE voucher_application DROP FOREIGN KEY IF EXISTS fk_va_cart;

-- Named from V16
ALTER TABLE basket           DROP FOREIGN KEY IF EXISTS fk_basket_va;

-- Named from V17
ALTER TABLE cart             DROP FOREIGN KEY IF EXISTS fk_cart_va;

-- ─── Step 2: Drop FK-support index on inventory_row ──────────────────────────

DROP INDEX IF EXISTS idx_inv_row_record_id ON inventory_row;

-- ─── Step 3: Alter PK columns — drop AUTO_INCREMENT, change to VARCHAR(36) ──────

ALTER TABLE `user`              MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE customer            MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE product             MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE product_variant     MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE `order`             MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE cart                MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE basket              MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE voucher             MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE voucher_application MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE inventory_record    MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE inventory_row       MODIFY id VARCHAR(36) NOT NULL;

-- ─── Step 4: Alter FK reference columns to VARCHAR(36) ──────────────────────────

ALTER TABLE `order`
    MODIFY customer_id VARCHAR(36) NOT NULL;

ALTER TABLE cart
    MODIFY customer_id            VARCHAR(36) NOT NULL,
    MODIFY product_id             VARCHAR(36) NOT NULL,
    MODIFY order_id               VARCHAR(36),
    MODIFY variant_id             VARCHAR(36),
    MODIFY voucher_application_id VARCHAR(36);

ALTER TABLE basket
    MODIFY product_id             VARCHAR(36) NOT NULL,
    MODIFY user_id                VARCHAR(36) NOT NULL,
    MODIFY variant_id             VARCHAR(36),
    MODIFY voucher_application_id VARCHAR(36);

ALTER TABLE product_variant
    MODIFY product_id VARCHAR(36) NOT NULL;

ALTER TABLE voucher
    MODIFY free_product_id VARCHAR(36),
    MODIFY free_variant_id VARCHAR(36);

ALTER TABLE voucher_application
    MODIFY basket_item_id  VARCHAR(36),
    MODIFY cart_id         VARCHAR(36),
    MODIFY free_product_id VARCHAR(36),
    MODIFY free_variant_id VARCHAR(36);

ALTER TABLE inventory_row
    MODIFY record_id VARCHAR(36) NOT NULL;

-- ─── Step 5: Recreate indexes on inventory_row ───────────────────────────────

DROP INDEX IF EXISTS idx_inv_row_code_power ON inventory_row;
CREATE INDEX idx_inv_row_record_id  ON inventory_row (record_id);
CREATE INDEX idx_inv_row_code_power ON inventory_row (record_id, product_code, power);

-- ─── Step 6: Re-enable FK checks ─────────────────────────────────────────────

SET FOREIGN_KEY_CHECKS = 1;

-- ─────────────────────────────────────────────────────────────────────────────
-- V19 — CHAR(36) to VARCHAR(36) Conversion
--
-- Converts all CHAR(36) columns to VARCHAR(36) to match Hibernate's default
-- expectations for String columns. This fixes the schema validation error that
-- occurs when entity annotations specify CHAR(36) but Hibernate expects VARCHAR(36).
--
-- The conversion preserves all data, constraints, indexes, and referential integrity.
-- ─────────────────────────────────────────────────────────────────────────────

-- ─── Step 1: Disable FK checks ───────────────────────────────────────────────

SET FOREIGN_KEY_CHECKS = 0;

-- ─── Step 2: Convert all primary key columns from CHAR(36) to VARCHAR(36) ────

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

-- ─── Step 3: Convert all foreign key reference columns from CHAR(36) to VARCHAR(36) ──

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

-- ─── Step 4: Re-enable FK checks ─────────────────────────────────────────────

SET FOREIGN_KEY_CHECKS = 1;

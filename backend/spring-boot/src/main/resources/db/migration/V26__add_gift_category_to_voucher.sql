-- V26: Add gift_category column to voucher table for deferred gift selection
-- Deferred gift vouchers define only a product category (CONTACT_LENS or ACCESSORIES)
-- and quantity; the actual product is chosen when the voucher is applied in the basket.
-- Backward compatibility: all existing vouchers have gift_category = NULL (pre-selected).

ALTER TABLE voucher
    ADD COLUMN gift_category VARCHAR(20) NULL;

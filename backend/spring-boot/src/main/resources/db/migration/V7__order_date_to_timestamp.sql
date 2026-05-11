-- ─────────────────────────────────────────────
-- V7 Timestamp Migration — orderdb
-- Migrate date fields from DATE to TIMESTAMP
-- Flyway managed — DO NOT edit manually after deployment
-- ─────────────────────────────────────────────

-- Rename and retype order.date → created_at TIMESTAMP
-- Preserve existing date values by converting to midnight (T00:00:00)
ALTER TABLE `order`
    CHANGE COLUMN date created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

-- Rename and retype cart.date → created_at TIMESTAMP
-- Preserve existing date values by converting to midnight (T00:00:00)
ALTER TABLE cart
    CHANGE COLUMN date created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

-- Add created_at TIMESTAMP to basket table
ALTER TABLE basket
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

-- Migration: Add dia, gdia, gdia_type columns to product table
-- Requirements: 1.1, 1.2, 1.3
-- Existing rows default to NULL; no data migration required.

ALTER TABLE product
    ADD COLUMN dia       DECIMAL(4,2)  NULL,
    ADD COLUMN gdia      DECIMAL(5,2)  NULL,
    ADD COLUMN gdia_type VARCHAR(30)   NULL;

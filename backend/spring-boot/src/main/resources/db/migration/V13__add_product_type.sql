-- V13 — Add type column to product table
-- All existing rows automatically get 'CONTACT_LENS' via the DEFAULT
-- Down migration: ALTER TABLE product DROP COLUMN type;

ALTER TABLE product
    ADD COLUMN type VARCHAR(20) NOT NULL DEFAULT 'CONTACT_LENS';

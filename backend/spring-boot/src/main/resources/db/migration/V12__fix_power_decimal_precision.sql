-- Fix power column precision from DECIMAL(4,1) to DECIMAL(4,2)
-- to correctly store values like 2.25, 2.75, 3.25, etc.

ALTER TABLE product_variant
    MODIFY COLUMN power DECIMAL(4, 2) NOT NULL;

ALTER TABLE inventory_row
    MODIFY COLUMN power DECIMAL(4, 2) NOT NULL;

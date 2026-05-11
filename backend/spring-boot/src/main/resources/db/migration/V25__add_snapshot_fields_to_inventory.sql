-- Add total_value to inventory_record
ALTER TABLE inventory_record
    ADD COLUMN total_value DECIMAL(15,2) NOT NULL DEFAULT 0.00;

-- Add snapshot fields to inventory_row
ALTER TABLE inventory_row
    ADD COLUMN price       DECIMAL(15,2),
    ADD COLUMN cost_price  DECIMAL(15,2),
    ADD COLUMN type        VARCHAR(100);

CREATE TABLE inventory_record (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(255) NOT NULL,
    note            TEXT,
    date            DATE NOT NULL,
    type            ENUM('IMPORT','EXPORT') NOT NULL,
    created_at      DATETIME NOT NULL,
    total_rows      INT NOT NULL DEFAULT 0,
    succeeded_count INT NOT NULL DEFAULT 0,
    failed_count    INT NOT NULL DEFAULT 0
);

CREATE TABLE inventory_row (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    record_id        INT NOT NULL,
    row_number       INT NOT NULL,
    product_code     VARCHAR(255) NOT NULL,
    power            DECIMAL(4,1) NOT NULL,
    quantity_in_file INT NOT NULL,
    delta_applied    INT NOT NULL DEFAULT 0,
    status           ENUM('SUCCEEDED','FAILED') NOT NULL,
    error_detail     TEXT,
    is_new           TINYINT(1) NOT NULL DEFAULT 0,
    is_deleted       TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_inv_row_record FOREIGN KEY (record_id) REFERENCES inventory_record(id)
);

CREATE INDEX idx_inv_row_record_id ON inventory_row(record_id);
CREATE INDEX idx_inv_row_code_power ON inventory_row(record_id, product_code, power);

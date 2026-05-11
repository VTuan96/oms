CREATE TABLE product_stock_event (
    id                  VARCHAR(36) NOT NULL PRIMARY KEY,
    product_id          VARCHAR(36) NOT NULL,
    variant_id          VARCHAR(36) NULL,
    delta               INT         NOT NULL,
    source              VARCHAR(30) NOT NULL,
    source_reference_id VARCHAR(36) NULL,
    created_at          DATETIME    NOT NULL,
    INDEX idx_pse_product_id (product_id),
    INDEX idx_pse_variant_id (variant_id),
    INDEX idx_pse_created_at (created_at)
);

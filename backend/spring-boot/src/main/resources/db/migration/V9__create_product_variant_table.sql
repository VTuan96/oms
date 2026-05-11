CREATE TABLE product_variant (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT           NOT NULL,
    power      DECIMAL(4, 1) NOT NULL,
    quantity   INT           NOT NULL DEFAULT 0,
    FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE,
    UNIQUE KEY uq_product_variant_power (product_id, power)
);

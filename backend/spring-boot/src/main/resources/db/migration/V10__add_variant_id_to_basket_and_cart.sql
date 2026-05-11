ALTER TABLE basket
    ADD COLUMN variant_id INT NULL,
    ADD CONSTRAINT fk_basket_variant FOREIGN KEY (variant_id) REFERENCES product_variant (id);

ALTER TABLE cart
    ADD COLUMN variant_id INT NULL,
    ADD CONSTRAINT fk_cart_variant FOREIGN KEY (variant_id) REFERENCES product_variant (id);

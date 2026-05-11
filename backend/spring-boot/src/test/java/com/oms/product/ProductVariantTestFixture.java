package com.oms.product;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Test fixture builder for ProductVariant entities.
 * Provides convenient methods to create ProductVariant instances for testing.
 */
public class ProductVariantTestFixture {

    private String id;
    private String productId;
    private BigDecimal power;
    private int quantity;

    public ProductVariantTestFixture() {
        this.id = UUID.randomUUID().toString();
        this.productId = UUID.randomUUID().toString();
        this.power = new BigDecimal("1.50");
        this.quantity = 10;
    }

    /**
     * Create a new ProductVariantTestFixture with default values.
     */
    public static ProductVariantTestFixture aProductVariant() {
        return new ProductVariantTestFixture();
    }

    /**
     * Set the variant ID.
     */
    public ProductVariantTestFixture withId(String id) {
        this.id = id;
        return this;
    }

    /**
     * Set the product ID (foreign key).
     */
    public ProductVariantTestFixture withProductId(String productId) {
        this.productId = productId;
        return this;
    }

    /**
     * Set the power rating.
     */
    public ProductVariantTestFixture withPower(BigDecimal power) {
        this.power = power;
        return this;
    }

    /**
     * Set the power rating from a double value.
     */
    public ProductVariantTestFixture withPower(double power) {
        this.power = new BigDecimal(String.valueOf(power));
        return this;
    }

    /**
     * Set the quantity (stock).
     */
    public ProductVariantTestFixture withQuantity(int quantity) {
        this.quantity = quantity;
        return this;
    }

    /**
     * Build and return the ProductVariant entity.
     */
    public ProductVariant build() {
        ProductVariant variant = new ProductVariant();
        variant.setId(this.id);
        variant.setProductId(this.productId);
        variant.setPower(this.power);
        variant.setQuantity(this.quantity);
        return variant;
    }
}

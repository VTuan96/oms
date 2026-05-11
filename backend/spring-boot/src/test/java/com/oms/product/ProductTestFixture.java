package com.oms.product;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Test fixture builder for Product entities.
 * Provides convenient methods to create Product instances for testing.
 */
public class ProductTestFixture {

    private String id;
    private String name;
    private String code;
    private int price;
    private Map<String, String> attributes;
    private Map<String, String> metadata;
    private BigDecimal costPrice;
    private ProductType type;
    private int totalQuantity;

    public ProductTestFixture() {
        this.id = UUID.randomUUID().toString();
        this.name = "Test Product";
        this.code = "TEST-001";
        this.price = 1000;
        this.attributes = new HashMap<>();
        this.attributes.put("packagingColor", "blue");
        this.metadata = new HashMap<>();
        this.costPrice = new BigDecimal("500.00");
        this.type = ProductType.CONTACT_LENS;
        this.totalQuantity = 100;
    }

    /**
     * Create a new ProductTestFixture with default values.
     */
    public static ProductTestFixture aProduct() {
        return new ProductTestFixture();
    }

    /**
     * Set the product ID.
     */
    public ProductTestFixture withId(String id) {
        this.id = id;
        return this;
    }

    /**
     * Set the product name.
     */
    public ProductTestFixture withName(String name) {
        this.name = name;
        return this;
    }

    /**
     * Set the product code.
     */
    public ProductTestFixture withCode(String code) {
        this.code = code;
        return this;
    }

    /**
     * Set the product price.
     */
    public ProductTestFixture withPrice(int price) {
        this.price = price;
        return this;
    }

    /**
     * Set the packaging color attribute.
     */
    public ProductTestFixture withPackagingColor(String color) {
        this.attributes.put("packagingColor", color);
        return this;
    }

    /**
     * Set a custom attribute.
     */
    public ProductTestFixture withAttribute(String key, String value) {
        this.attributes.put(key, value);
        return this;
    }

    /**
     * Set the cost price.
     */
    public ProductTestFixture withCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
        return this;
    }

    /**
     * Set the product type.
     */
    public ProductTestFixture withType(ProductType type) {
        this.type = type;
        return this;
    }

    /**
     * Set the total quantity.
     */
    public ProductTestFixture withTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
        return this;
    }

    /**
     * Build and return the Product entity.
     */
    public Product build() {
        Product product = new Product();
        product.setId(this.id);
        product.setName(this.name);
        product.setCode(this.code);
        product.setPrice(this.price);
        product.setAttributes(this.attributes);
        product.setMetadata(this.metadata);
        product.setCostPrice(this.costPrice);
        product.setType(this.type);
        product.setTotalQuantity(this.totalQuantity);
        return product;
    }
}

package com.oms.product;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Test data initializer for Product Variant Search tests.
 * Provides methods to create consistent test data for integration tests.
 */
@Component
public class ProductVariantSearchTestDataInitializer {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;

    public ProductVariantSearchTestDataInitializer(
            ProductRepository productRepository,
            ProductVariantRepository productVariantRepository) {
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
    }

    /**
     * Initialize test data with standard products and variants.
     * Creates:
     * - 3 products: "Contact Lens Pro", "Contact Lens Basic", "Solution"
     * - Multiple variants for each product with different powers and quantities
     *
     * @return List of created ProductVariant entities
     */
    public List<ProductVariant> initializeStandardTestData() {
        List<ProductVariant> variants = new ArrayList<>();

        // Product 1: Contact Lens Pro
        Product product1 = ProductTestFixture.aProduct()
                .withName("Contact Lens Pro")
                .withCode("CLP-001")
                .withPrice(2500)
                .withPackagingColor("blue")
                .build();
        productRepository.save(product1);

        // Variants for Product 1
        variants.add(productVariantRepository.save(
                ProductVariantTestFixture.aProductVariant()
                        .withProductId(product1.getId())
                        .withPower(1.50)
                        .withQuantity(100)
                        .build()
        ));

        variants.add(productVariantRepository.save(
                ProductVariantTestFixture.aProductVariant()
                        .withProductId(product1.getId())
                        .withPower(2.00)
                        .withQuantity(50)
                        .build()
        ));

        variants.add(productVariantRepository.save(
                ProductVariantTestFixture.aProductVariant()
                        .withProductId(product1.getId())
                        .withPower(2.50)
                        .withQuantity(0)
                        .build()
        ));

        // Product 2: Contact Lens Basic
        Product product2 = ProductTestFixture.aProduct()
                .withName("Contact Lens Basic")
                .withCode("CLB-001")
                .withPrice(1500)
                .withPackagingColor("green")
                .build();
        productRepository.save(product2);

        // Variants for Product 2
        variants.add(productVariantRepository.save(
                ProductVariantTestFixture.aProductVariant()
                        .withProductId(product2.getId())
                        .withPower(1.50)
                        .withQuantity(200)
                        .build()
        ));

        variants.add(productVariantRepository.save(
                ProductVariantTestFixture.aProductVariant()
                        .withProductId(product2.getId())
                        .withPower(1.75)
                        .withQuantity(75)
                        .build()
        ));

        // Product 3: Solution
        Product product3 = ProductTestFixture.aProduct()
                .withName("Solution")
                .withCode("SOL-001")
                .withPrice(500)
                .withPackagingColor("clear")
                .build();
        productRepository.save(product3);

        // Variants for Product 3
        variants.add(productVariantRepository.save(
                ProductVariantTestFixture.aProductVariant()
                        .withProductId(product3.getId())
                        .withPower(0.00)
                        .withQuantity(500)
                        .build()
        ));

        return variants;
    }

    /**
     * Create a product with variants for testing.
     *
     * @param name Product name
     * @param code Product code
     * @param price Product price
     * @param powers List of power ratings for variants
     * @param quantities List of quantities for variants (must match powers length)
     * @return List of created ProductVariant entities
     */
    public List<ProductVariant> createProductWithVariants(
            String name, String code, int price,
            List<BigDecimal> powers, List<Integer> quantities) {

        if (powers.size() != quantities.size()) {
            throw new IllegalArgumentException("Powers and quantities lists must have the same length");
        }

        Product product = ProductTestFixture.aProduct()
                .withName(name)
                .withCode(code)
                .withPrice(price)
                .build();
        productRepository.save(product);

        List<ProductVariant> variants = new ArrayList<>();
        for (int i = 0; i < powers.size(); i++) {
            ProductVariant variant = productVariantRepository.save(
                    ProductVariantTestFixture.aProductVariant()
                            .withProductId(product.getId())
                            .withPower(powers.get(i))
                            .withQuantity(quantities.get(i))
                            .build()
            );
            variants.add(variant);
        }

        return variants;
    }

    /**
     * Create a product without variants.
     *
     * @param name Product name
     * @param code Product code
     * @param price Product price
     * @return Created Product entity
     */
    public Product createProduct(String name, String code, int price) {
        Product product = ProductTestFixture.aProduct()
                .withName(name)
                .withCode(code)
                .withPrice(price)
                .build();
        return productRepository.save(product);
    }

    /**
     * Create a variant for an existing product.
     *
     * @param productId Product ID
     * @param power Power rating
     * @param quantity Stock quantity
     * @return Created ProductVariant entity
     */
    public ProductVariant createVariant(String productId, BigDecimal power, int quantity) {
        ProductVariant variant = ProductVariantTestFixture.aProductVariant()
                .withProductId(productId)
                .withPower(power)
                .withQuantity(quantity)
                .build();
        return productVariantRepository.save(variant);
    }

    /**
     * Create a variant for an existing product.
     *
     * @param productId Product ID
     * @param power Power rating (as double)
     * @param quantity Stock quantity
     * @return Created ProductVariant entity
     */
    public ProductVariant createVariant(String productId, double power, int quantity) {
        return createVariant(productId, new BigDecimal(String.valueOf(power)), quantity);
    }

    /**
     * Clear all test data from repositories.
     */
    public void clearTestData() {
        productVariantRepository.deleteAll();
        productRepository.deleteAll();
    }
}

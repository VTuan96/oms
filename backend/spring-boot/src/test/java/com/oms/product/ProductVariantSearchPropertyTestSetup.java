package com.oms.product;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.providers.TypeUsage;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Property-based test setup and generators for Product Variant Search tests.
 * Provides jqwik Arbitrary generators for creating test data.
 */
public class ProductVariantSearchPropertyTestSetup {

    /**
     * Generate arbitrary ProductVariant entities.
     * Creates variants with random IDs, product IDs, powers, and quantities.
     */
    public static Arbitrary<ProductVariant> productVariants() {
        return Combinators.combine(
                uuids(),
                uuids(),
                powers(),
                quantities()
        ).as((id, productId, power, quantity) ->
                ProductVariantTestFixture.aProductVariant()
                        .withId(id)
                        .withProductId(productId)
                        .withPower(power)
                        .withQuantity(quantity)
                        .build()
        );
    }

    /**
     * Generate arbitrary Product entities.
     * Creates products with random names, codes, prices, and attributes.
     */
    public static Arbitrary<Product> products() {
        return Combinators.combine(
                uuids(),
                productNames(),
                productCodes(),
                prices()
        ).as((id, name, code, price) ->
                ProductTestFixture.aProduct()
                        .withId(id)
                        .withName(name)
                        .withCode(code)
                        .withPrice(price)
                        .build()
        );
    }

    /**
     * Generate arbitrary UUID strings.
     */
    public static Arbitrary<String> uuids() {
        return Arbitraries.strings()
                .alpha()
                .numeric()
                .ofLength(36)
                .map(s -> String.format("%s-%s-%s-%s-%s",
                        s.substring(0, 8),
                        s.substring(8, 12),
                        s.substring(12, 16),
                        s.substring(16, 20),
                        s.substring(20, 36)
                ));
    }

    /**
     * Generate arbitrary product names.
     * Examples: "Contact Lens Pro", "Solution", "Accessories"
     */
    public static Arbitrary<String> productNames() {
        return Arbitraries.of(
                "Contact Lens Pro",
                "Contact Lens Basic",
                "Solution",
                "Accessories",
                "Lens Case",
                "Cleaning Solution",
                "Premium Lens",
                "Budget Lens"
        );
    }

    /**
     * Generate arbitrary product codes.
     * Examples: "CLP-001", "CLB-001", "SOL-001"
     */
    public static Arbitrary<String> productCodes() {
        return Arbitraries.strings()
                .alpha()
                .ofLength(3)
                .map(s -> s.toUpperCase() + "-" + String.format("%03d", (int) (Math.random() * 1000)));
    }

    /**
     * Generate arbitrary filter strings (for name/code filtering).
     * Can be null, empty, or a substring of product names/codes.
     */
    public static Arbitrary<String> filterStrings() {
        return Arbitraries.oneOf(
                Arbitraries.just(null),
                Arbitraries.just(""),
                Arbitraries.of("Lens", "Contact", "Solution", "Pro", "Basic", "Accessories"),
                Arbitraries.strings().alpha().ofLength(1)
        );
    }

    /**
     * Generate arbitrary product prices.
     * Range: 100 to 5000
     */
    public static Arbitrary<Integer> prices() {
        return Arbitraries.integers().between(100, 5000);
    }

    /**
     * Generate arbitrary power ratings.
     * Range: 0.00 to 9.99 with 2 decimal places
     */
    public static Arbitrary<BigDecimal> powers() {
        return Arbitraries.integers()
                .between(0, 999)
                .map(i -> new BigDecimal(i).divide(new BigDecimal(100)));
    }

    /**
     * Generate arbitrary quantities (stock levels).
     * Range: 0 to 1000
     */
    public static Arbitrary<Integer> quantities() {
        return Arbitraries.integers().between(0, 1000);
    }

    /**
     * Generate arbitrary boolean values for inStock filter.
     * Can be null, true, or false.
     */
    public static Arbitrary<Boolean> inStockFilters() {
        return Arbitraries.oneOf(
                Arbitraries.just(null),
                Arbitraries.just(true),
                Arbitraries.just(false)
        );
    }

    /**
     * Generate arbitrary page numbers.
     * Range: 0 to 10
     */
    public static Arbitrary<Integer> pageNumbers() {
        return Arbitraries.integers().between(0, 10);
    }

    /**
     * Generate arbitrary page sizes.
     * Range: 1 to 100
     */
    public static Arbitrary<Integer> pageSizes() {
        return Arbitraries.integers().between(1, 100);
    }
}

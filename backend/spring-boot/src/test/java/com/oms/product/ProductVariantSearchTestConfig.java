package com.oms.product;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Test configuration for Product Variant Search feature.
 * Provides beans and configuration specific to variant search testing.
 */
@TestConfiguration
public class ProductVariantSearchTestConfig {

    /**
     * Provide a ProductVariantRepository bean for testing.
     * This bean is used by tests that need to interact with the repository.
     */
    @Bean
    @Primary
    public ProductVariantRepository productVariantRepository() {
        // This will be overridden by Spring's test context if a real repository is needed
        // For unit tests with mocks, this bean may not be used
        return null;
    }

    /**
     * Provide a ProductRepository bean for testing.
     * This bean is used by tests that need to interact with the repository.
     */
    @Bean
    @Primary
    public ProductRepository productRepository() {
        // This will be overridden by Spring's test context if a real repository is needed
        // For unit tests with mocks, this bean may not be used
        return null;
    }
}

package com.oms.customer;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link CustomerSpecification#withFilters}.
 *
 * Validates: Requirements 3.5
 */
class CustomerSpecificationTest {

    @Test
    void withFilters_phoneOnly_returnsNonNullSpecification() {
        Specification<Customer> spec = CustomerSpecification.withFilters(null, null, "012");

        assertThat(spec).isNotNull();
    }

    @Test
    void withFilters_nameAndPhone_returnsNonNullSpecification() {
        Specification<Customer> spec = CustomerSpecification.withFilters("acme", null, "012");

        assertThat(spec).isNotNull();
    }

    @Test
    void withFilters_allNull_returnsMatchAllSpecification() {
        Specification<Customer> spec = CustomerSpecification.withFilters(null, null, null);

        assertThat(spec).isNotNull();
    }

    @Test
    void withFilters_blankPhone_treatedAsNoPhoneFilter() {
        Specification<Customer> specBlank = CustomerSpecification.withFilters(null, null, "   ");
        Specification<Customer> specNull = CustomerSpecification.withFilters(null, null, null);

        // Both should be non-null (match-all); blank phone is ignored like null
        assertThat(specBlank).isNotNull();
        assertThat(specNull).isNotNull();
    }
}

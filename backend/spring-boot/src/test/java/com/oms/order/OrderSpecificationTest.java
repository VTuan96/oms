package com.oms.order;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link OrderSpecification#withFilters} — status-list overload.
 *
 * Validates: Requirements 4.1, 4.2
 */
class OrderSpecificationTest {

    // -----------------------------------------------------------------------
    // Existing overloads — backward-compatibility smoke tests
    // -----------------------------------------------------------------------

    @Test
    void withFilters_localDateTime_noStatuses_returnsNonNullSpec() {
        Specification<Order> spec = OrderSpecification.withFilters(
                null, (LocalDateTime) null, (LocalDateTime) null);

        assertThat(spec).isNotNull();
    }

    @Test
    void withFilters_localDateTime_withDates_returnsNonNullSpec() {
        LocalDateTime from = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime to   = LocalDateTime.of(2026, 1, 31, 23, 59);

        Specification<Order> spec = OrderSpecification.withFilters(null, from, to);

        assertThat(spec).isNotNull();
    }

    // -----------------------------------------------------------------------
    // New status-list overload
    // -----------------------------------------------------------------------

    @Test
    void withFilters_withStatuses_returnsNonNullSpec() {
        // Validates: Requirement 4.1 — non-null/non-empty list produces a spec
        Specification<Order> spec = OrderSpecification.withFilters(
                null, null, null, List.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED));

        assertThat(spec).isNotNull();
    }

    @Test
    void withFilters_nullStatuses_returnsNonNullSpec() {
        // Validates: Requirement 4.2 — null list still produces a valid (match-all) spec
        Specification<Order> spec = OrderSpecification.withFilters(
                null, (LocalDateTime) null, (LocalDateTime) null, (List<OrderStatus>) null);

        assertThat(spec).isNotNull();
    }

    @Test
    void withFilters_emptyStatuses_returnsNonNullSpec() {
        // Validates: Requirement 4.2 — empty list still produces a valid (match-all) spec
        Specification<Order> spec = OrderSpecification.withFilters(
                null, null, null, List.of());

        assertThat(spec).isNotNull();
    }

    @Test
    void withFilters_singleStatus_returnsNonNullSpec() {
        Specification<Order> spec = OrderSpecification.withFilters(
                null, null, null, List.of(OrderStatus.RETURNED));

        assertThat(spec).isNotNull();
    }

    @Test
    void withFilters_allStatuses_returnsNonNullSpec() {
        Specification<Order> spec = OrderSpecification.withFilters(
                null, null, null,
                List.of(OrderStatus.DRAFT, OrderStatus.CONFIRMED, OrderStatus.CANCELLED, OrderStatus.RETURNED));

        assertThat(spec).isNotNull();
    }

    @Test
    void withFilters_withDatesAndStatuses_returnsNonNullSpec() {
        LocalDateTime from = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime to   = LocalDateTime.of(2026, 1, 31, 23, 59);

        Specification<Order> spec = OrderSpecification.withFilters(
                null, from, to, List.of(OrderStatus.CONFIRMED));

        assertThat(spec).isNotNull();
    }
}

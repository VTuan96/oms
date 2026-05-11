package com.oms.order;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderSpecification {

    private OrderSpecification() {}

    // Note: customerName filter is not supported after JPA relationship removal.
    // Customer name filtering must be done at the service layer if needed.
    public static Specification<Order> withFilters(String customerName, LocalDate from, LocalDate to) {
        return withFilters(customerName, from, to, null);
    }

    public static Specification<Order> withFilters(String customerName, LocalDate from, LocalDate to, String orderId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from.atStartOfDay()));
            }

            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to.atTime(23, 59, 59)));
            }

            if (orderId != null && !orderId.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("id")), "%" + orderId.toLowerCase() + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Order> withFilters(String customerName, LocalDateTime from, LocalDateTime to) {
        return withFilters(customerName, from, to, null);
    }

    public static Specification<Order> withFilters(
            String customerName,
            LocalDateTime from,
            LocalDateTime to,
            List<OrderStatus> statuses) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            }

            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
            }

            if (statuses != null && !statuses.isEmpty()) {
                predicates.add(root.get("status").in(statuses));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

package com.oms.order;

import com.oms.customer.Customer;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderSpecification {

    private OrderSpecification() {}

    public static Specification<Order> withFilters(String customerName, LocalDate from, LocalDate to) {
        return withFilters(customerName, from, to, null);
    }

    public static Specification<Order> withFilters(String customerName, LocalDate from, LocalDate to, String orderId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (customerName != null && !customerName.isBlank()) {
                Subquery<String> customerSubquery = query.subquery(String.class);
                var customerRoot = customerSubquery.from(Customer.class);
                customerSubquery.select(customerRoot.get("id"))
                    .where(cb.like(cb.lower(customerRoot.get("name")), "%" + customerName.toLowerCase() + "%"));
                predicates.add(root.get("customerId").in(customerSubquery));
            }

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

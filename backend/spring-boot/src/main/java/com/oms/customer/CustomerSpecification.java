package com.oms.customer;

import org.springframework.data.jpa.domain.Specification;

public class CustomerSpecification {

    public static Specification<Customer> withFilters(String name, CustomerType type, String phone) {
        Specification<Customer> spec = Specification.where(null);

        if (name != null && !name.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
        }

        if (type != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("type"), type));
        }

        if (phone != null && !phone.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("phone")), "%" + phone.toLowerCase() + "%"));
        }

        return spec;
    }
}

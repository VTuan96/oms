package com.oms.product;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;

public class ProductVariantSpecification {

    public static Specification<ProductVariant> withFilters(
            String name, String code, Boolean inStock, List<BigDecimal> powers) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Name/code filters require a subquery on Product
            if ((name != null && !name.isBlank()) || (code != null && !code.isBlank())) {
                Subquery<String> productSubquery = query.subquery(String.class);
                var productRoot = productSubquery.from(Product.class);
                productSubquery.select(productRoot.get("id"));

                List<Predicate> productPredicates = new ArrayList<>();
                if (name != null && !name.isBlank()) {
                    productPredicates.add(cb.like(cb.lower(productRoot.get("name")), "%" + name.toLowerCase() + "%"));
                }
                if (code != null && !code.isBlank()) {
                    productPredicates.add(cb.like(cb.lower(productRoot.get("code")), "%" + code.toLowerCase() + "%"));
                }
                // Name and code filters use OR logic — match either name OR code
                if (productPredicates.size() > 1) {
                    productSubquery.where(cb.or(productPredicates.toArray(new Predicate[0])));
                } else {
                    productSubquery.where(productPredicates.toArray(new Predicate[0]));
                }
                predicates.add(root.get("productId").in(productSubquery));
            }

            // Power filter (multi-value IN)
            if (powers != null && !powers.isEmpty()) {
                predicates.add(root.get("power").in(powers));
            }

            // InStock filter
            if (inStock != null) {
                if (inStock) {
                    predicates.add(cb.gt(root.get("quantity"), 0));
                } else {
                    predicates.add(cb.equal(root.get("quantity"), 0));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

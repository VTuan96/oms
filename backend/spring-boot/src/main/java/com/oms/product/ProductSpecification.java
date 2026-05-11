package com.oms.product;

import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Subquery;
import java.math.BigDecimal;
import java.util.List;

public class ProductSpecification {

    public static Specification<Product> withFilters(String name, String code, Boolean inStock, List<BigDecimal> powers, ProductType type, BigDecimal dia, BigDecimal gdia, GDiaType gdiaType) {
        Specification<Product> spec = Specification.where(null);

        if (name != null && !name.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
        }

        if (code != null && !code.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("code")), "%" + code.toLowerCase() + "%"));
        }

        if (inStock != null) {
            if (inStock) {
                spec = spec.and((root, query, cb) ->
                        cb.gt(root.get("totalQuantity"), 0));
            } else {
                spec = spec.and((root, query, cb) ->
                        cb.le(root.get("totalQuantity"), 0));
            }
        }

        if (powers != null && !powers.isEmpty()) {
            spec = spec.and((root, query, cb) -> {
                // Use a subquery since ProductVariant is not a mapped association on Product
                Subquery<String> variantSubquery = query.subquery(String.class);
                var variantRoot = variantSubquery.from(ProductVariant.class);
                variantSubquery.select(variantRoot.get("productId"));
                variantSubquery.where(
                    cb.and(
                        variantRoot.get("power").in(powers),
                        cb.gt(variantRoot.get("quantity"), 0)
                    )
                );
                return root.get("id").in(variantSubquery);
            });
        }

        if (type != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("type"), type));
        }

        if (dia != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("dia"), dia));
        }

        if (gdia != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("gdia"), gdia));
        }

        if (gdiaType != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("gdiaType"), gdiaType));
        }

        return spec;
    }
}

package com.oms.product.dto;

import java.math.BigDecimal;

public record VariantListItem(
    String variantId,
    String productId,
    String productName,
    String productCode,
    int productPrice,
    String packagingColor,
    BigDecimal power,
    int quantity
) {}

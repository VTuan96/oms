package com.oms.product.dto;

import java.math.BigDecimal;

public record VariantResponse(String id, BigDecimal power, int quantity) {}

package com.oms.product.dto;

import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

public record VariantRequest(String id, BigDecimal power, @Min(0) int quantity) {}

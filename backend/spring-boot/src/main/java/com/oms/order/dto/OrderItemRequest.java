package com.oms.order.dto;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemRequest {

    private String productId;

    @Min(1)
    private int quantity;

    private String variantId;
}

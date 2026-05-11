package com.oms.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class CreateOrderRequest {

    private String customerId;
    private String note;
    private LocalDateTime date;

    @NotEmpty
    @Valid
    private List<OrderItemRequest> items;
}

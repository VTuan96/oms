package com.oms.order.dto;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateItemRequest {

    @Min(1)
    private int quantity;
}

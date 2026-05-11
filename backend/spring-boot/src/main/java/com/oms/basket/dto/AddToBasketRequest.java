package com.oms.basket.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddToBasketRequest {

    @NotBlank
    private String productId;

    private String variantId;
}

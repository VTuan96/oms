package com.oms.basket.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class BasketItemResponse {

    private String id;
    private String productId;
    private String productName;
    private String productCode;
    private int price;
    private Integer originalPrice;
    private int quantity;
    private String variantId;
    private BigDecimal power;
    private Integer variantQuantity;
    private VoucherApplicationSummary voucherApplication;
}

package com.oms.order.dto;

import com.oms.basket.dto.VoucherApplicationSummary;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CartItemResponse {

    private String id;
    private String productId;
    private String productName;
    private String productCode;
    private int price;
    private Integer originalPrice; // null if no voucher applied
    private int quantity;
    private String variantId;
    private BigDecimal power;
    private VoucherApplicationSummary voucherApplication;
}

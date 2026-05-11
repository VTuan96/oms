package com.oms.order.dto;

import lombok.Data;

@Data
public class BrokenCartItemInfo {
    private String cartItemId;
    private String productId;
    private String productName;
    private String variantId;   // nullable
    private int quantity;
    private String voucherCode;
    /** Human-readable explanation of why this item is broken. */
    private String reason;
}

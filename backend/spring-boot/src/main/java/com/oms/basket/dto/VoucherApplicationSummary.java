package com.oms.basket.dto;

import com.oms.voucher.VoucherType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class VoucherApplicationSummary {

    private String voucherCode;
    private VoucherType voucherType;
    private Integer discountAmount;
    private String freeProductId;
    private String freeItemId;
}

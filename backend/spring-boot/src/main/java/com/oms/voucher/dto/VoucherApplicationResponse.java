package com.oms.voucher.dto;

import com.oms.voucher.DiscountType;
import com.oms.voucher.VoucherType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VoucherApplicationResponse {

    private String id;
    private String voucherCode;
    private VoucherType voucherType;
    private DiscountType discountType;
    private Integer discountValue;
    private Integer discountAmount;
    private String freeProductId;
    private String freeVariantId;
    private Integer freeProductQuantity;
    private LocalDateTime appliedAt;
    private LocalDateTime reversedAt;
}

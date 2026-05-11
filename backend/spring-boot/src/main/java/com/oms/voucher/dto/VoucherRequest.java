package com.oms.voucher.dto;

import com.oms.voucher.DiscountType;
import com.oms.voucher.GiftCategory;
import com.oms.voucher.VoucherType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class VoucherRequest {

    @NotBlank
    private String code;

    @NotNull
    private VoucherType type;

    private LocalDate validFrom;
    private LocalDate validUntil;

    // DISCOUNT fields
    private DiscountType discountType;
    private Integer discountValue;

    // FREE_PRODUCT fields — pre-selected gift
    private String freeProductId;
    private String freeVariantId;
    private Integer freeProductQuantity;

    // FREE_PRODUCT fields — deferred gift (mutually exclusive with freeProductId)
    private GiftCategory giftCategory;
}

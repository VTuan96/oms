package com.oms.voucher.dto;

import com.oms.voucher.DiscountType;
import com.oms.voucher.GiftCategory;
import com.oms.voucher.VoucherStatus;
import com.oms.voucher.VoucherType;
import lombok.Data;

import java.time.LocalDate;

@Data
public class VoucherResponse {

    private String id;
    private String code;
    private VoucherType type;
    private VoucherStatus status;
    private LocalDate validFrom;
    private LocalDate validUntil;

    // DISCOUNT fields
    private DiscountType discountType;
    private Integer discountValue;

    // FREE_PRODUCT fields — pre-selected gift
    private String freeProductId;
    private String freeVariantId;
    private Integer freeProductQuantity;

    // FREE_PRODUCT fields — deferred gift
    private GiftCategory giftCategory;

    /** "Pre-Selected Gift", "Deferred Gift", or "Discount" */
    private String voucherTypeLabel;

    /** "Contact Lens", "Accessories", or null */
    private String giftCategoryLabel;
}

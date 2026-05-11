package com.oms.basket.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplyVoucherRequest {
    private String code;

    /** Required for deferred gift vouchers — the product the customer chose */
    private String selectedProductId;

    /** Required for deferred CONTACT_LENS gift vouchers — the variant (power) chosen */
    private String selectedVariantId;
}

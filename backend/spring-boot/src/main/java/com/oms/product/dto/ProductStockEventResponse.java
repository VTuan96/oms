package com.oms.product.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductStockEventResponse {

    private String id;
    private String productId;
    private String variantId;
    private int delta;
    private int quantityBefore;
    private int quantityAfter;
    private String source;
    private String sourceReferenceId;
    private String createdAt;
}

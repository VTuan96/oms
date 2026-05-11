package com.oms.order.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderSummaryResponse {

    private String id;
    private String status;
    private int totalPrice;
    private int totalQuantity;
    private String date;
    private String note;
    private String cancelReason;
}

package com.oms.order.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OrderDetailResponse {

    private String id;
    private String customerId;
    private String customerName;
    private int totalPrice;
    private int totalQuantity;
    private String date;
    private String note;
    private String cancelReason;
    private String status;
    private List<CartItemResponse> items;
}

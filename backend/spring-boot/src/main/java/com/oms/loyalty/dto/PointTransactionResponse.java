package com.oms.loyalty.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PointTransactionResponse {

    private String id;
    private String customerId;
    private String orderId;
    private String type;
    private int pointChange;
    private int balanceAfter;
    private String description;
    private String status;
    private String createdAt;
    private String createdBy;
}

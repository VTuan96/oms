package com.oms.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerOrderSummary {
    private String customerId;
    private String customerName;
    private int orderCount;
    private int totalRevenue;
}

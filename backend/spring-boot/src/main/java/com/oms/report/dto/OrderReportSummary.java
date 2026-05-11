package com.oms.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderReportSummary {
    private int totalOrders;
    private int totalRevenue;
    private List<CustomerOrderSummary> byCustomer;
    private List<IndividualOrderRow> orders;
}

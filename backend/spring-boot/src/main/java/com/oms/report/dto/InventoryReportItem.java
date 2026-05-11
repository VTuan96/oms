package com.oms.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class InventoryReportItem {
    private String productId;
    private String name;
    private String code;
    private int price;
    private int totalQuantity;
}

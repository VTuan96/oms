package com.oms.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SalesReportItem {
    private String productId;
    private String name;
    private String code;
    private int totalSold;
}

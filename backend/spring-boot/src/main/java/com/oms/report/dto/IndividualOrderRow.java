package com.oms.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IndividualOrderRow {
    private String orderId;
    private String customerName;
    private String status;
    private String date;        // formatted as yyyy-MM-dd HH:mm:ss
    private int totalPrice;
}

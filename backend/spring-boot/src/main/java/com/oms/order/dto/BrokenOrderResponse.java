package com.oms.order.dto;

import lombok.Data;
import java.util.List;

@Data
public class BrokenOrderResponse {
    private String orderId;
    private String customerId;
    private String customerName;
    private String orderDate;
    private List<BrokenCartItemInfo> brokenItems;
}

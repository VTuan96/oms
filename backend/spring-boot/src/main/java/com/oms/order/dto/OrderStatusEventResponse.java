package com.oms.order.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderStatusEventResponse {

    private String id;
    private String orderId;
    private String fromStatus;
    private String toStatus;
    private String reason;
    private String occurredAt;
}

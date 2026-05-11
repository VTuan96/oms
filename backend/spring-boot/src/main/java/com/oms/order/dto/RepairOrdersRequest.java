package com.oms.order.dto;

import lombok.Data;
import java.util.List;

@Data
public class RepairOrdersRequest {
    private List<String> orderIds;
}

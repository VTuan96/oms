package com.oms.order.dto;

import lombok.Data;
import java.util.List;

@Data
public class RepairResultResponse {
    private int repairedCount;
    private int skippedCount;
    private List<String> repairedItems;  // cart item IDs that were repaired
    private List<String> skippedItems;   // cart item IDs already having a stock event
}

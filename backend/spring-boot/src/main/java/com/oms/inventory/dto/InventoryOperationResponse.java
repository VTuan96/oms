package com.oms.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;
import java.util.List;

@Getter
@AllArgsConstructor
public class InventoryOperationResponse {
    private String recordId;
    private int totalRows;
    private int succeededCount;
    private int failedCount;
    private BigDecimal totalValue;
    private List<FailedRowResult> failedRows;
}

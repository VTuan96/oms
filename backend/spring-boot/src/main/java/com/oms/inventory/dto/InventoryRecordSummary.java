package com.oms.inventory.dto;

import com.oms.inventory.InventoryType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class InventoryRecordSummary {
    private String id;
    private String name;
    private String note;
    private LocalDate date;
    private InventoryType type;
    private int totalRows;
    private int succeededCount;
    private int failedCount;
    private BigDecimal totalValue;
}

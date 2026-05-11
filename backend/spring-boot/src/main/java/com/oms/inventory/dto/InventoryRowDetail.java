package com.oms.inventory.dto;

import com.oms.inventory.RowStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class InventoryRowDetail {
    private int rowNumber;
    private String productCode;
    private BigDecimal power;
    private int quantityInFile;
    private int deltaApplied;
    private RowStatus status;
    private String errorDetail;
    private boolean isNew;
    private boolean isDeleted;
    // Snapshot fields
    private BigDecimal price;
    private BigDecimal costPrice;
    private String type;
}

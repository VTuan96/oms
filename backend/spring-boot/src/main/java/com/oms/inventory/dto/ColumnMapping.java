package com.oms.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ColumnMapping {
    @NotNull private Integer productCodeColumn;
    private Integer productNameColumn;
    @NotNull private Integer powerColumn;
    @NotNull private Integer quantityColumn;
    private Integer priceColumn;
    private Integer typeColumn;
    private Integer costPriceColumn;
    private Integer diaColumn;
    private Integer gdiaColumn;
    private Integer gdiaTypeColumn;
}

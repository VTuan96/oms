package com.oms.inventory.dto;

import com.oms.inventory.InventoryType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor
public class InventoryRequest {
    @NotBlank private String name;
    private String note;
    @NotNull private LocalDate date;
    @NotNull private InventoryType type;
    @NotNull @Valid private ColumnMapping columnMapping;
}

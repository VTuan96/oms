package com.oms.inventory;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class ParsedRow {
    private int rowNumber;
    private String productCode;
    private BigDecimal power;
    private int quantityInFile;
    private String productName;
    private BigDecimal price;       // col 7 × 1000 (import only, nullable)
    private BigDecimal costPrice;   // col 10 × 1000 (import only, nullable)
    private String type;            // col 6 (import) or col 6 (export lookup context, nullable)
    private BigDecimal value;       // col 11 × 1000 (both types, nullable — for total_value)
    private BigDecimal dia;         // col 12 (import only, nullable)
    private BigDecimal gdia;        // col 13 (import only, nullable)
    private String gdiaType;        // col 14 (import only, nullable)
    private String errorDetail;     // null if valid

    public boolean isValid() {
        return errorDetail == null;
    }
}

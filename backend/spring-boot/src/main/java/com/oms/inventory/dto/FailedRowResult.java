package com.oms.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FailedRowResult {
    private int rowNumber;
    private String errorDetail;
}

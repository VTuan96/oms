package com.oms.product.dto;

import com.oms.product.GDiaType;
import com.oms.product.ProductType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponse {
    private String id;
    private String name;
    private String code;
    private int price;
    private ProductType type;
    private BigDecimal dia;
    private BigDecimal gdia;
    private GDiaType gdiaType;
    private Map<String, String> attributes;
    private Map<String, String> metadata;
    private List<VariantResponse> variants;
    private int totalQuantity;
}

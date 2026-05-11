package com.oms.product.dto;

import com.oms.product.GDiaType;
import com.oms.product.ProductType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class ProductRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String code;

    @Min(0)
    private int price;

    @NotNull
    private ProductType type = ProductType.CONTACT_LENS;

    private Integer totalQuantity;

    private BigDecimal dia;
    private BigDecimal gdia;
    private GDiaType gdiaType;

    private Map<String, String> attributes = new HashMap<>();
    private Map<String, String> metadata = new HashMap<>();
    private List<VariantRequest> variants = new ArrayList<>();
}

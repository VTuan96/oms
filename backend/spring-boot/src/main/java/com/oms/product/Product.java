package com.oms.product;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "product")
public class Product {

    @Id
    @Column(length = 36)
    private String id;

    @PrePersist
    private void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }

    private String name;
    private String code;
    private int price;

    @Column
    @Convert(converter = JsonMapConverter.class)
    private Map<String, String> attributes = new HashMap<>();

    @Column
    @Convert(converter = JsonMapConverter.class)
    private Map<String, String> metadata = new HashMap<>();

    @Column(name = "cost_price", precision = 15, scale = 2)
    private BigDecimal costPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ProductType type = ProductType.CONTACT_LENS;

    @Column(name = "dia", precision = 4, scale = 2)
    private BigDecimal dia;

    @Column(name = "gdia", precision = 5, scale = 2)
    private BigDecimal gdia;

    @Enumerated(EnumType.STRING)
    @Column(name = "gdia_type", length = 30)
    private GDiaType gdiaType;

    @Column(nullable = false)
    private int totalQuantity = 0;

    @Version
    private int version;
}

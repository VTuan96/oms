package com.oms.inventory;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "inventory_row")
public class InventoryRow {

    @Id
    @Column(length = 36)
    private String id;

    @PrePersist
    private void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "record_id", nullable = false)
    private InventoryRecord record;

    @Column(nullable = false)
    private int rowNumber;

    @Column(nullable = false)
    private String productCode;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal power;

    @Column(nullable = false)
    private int quantityInFile;

    @Column(nullable = false)
    private int deltaApplied;

    @Column(precision = 15, scale = 2)
    private BigDecimal price;

    @Column(name = "cost_price", precision = 15, scale = 2)
    private BigDecimal costPrice;

    @Column
    private String type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RowStatus status;

    @Column(columnDefinition = "TEXT")
    private String errorDetail;

    @Column(nullable = false)
    private boolean isNew;

    @Column(nullable = false)
    private boolean isDeleted;
}

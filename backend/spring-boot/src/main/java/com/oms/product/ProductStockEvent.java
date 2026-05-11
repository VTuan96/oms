package com.oms.product;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "product_stock_event")
public class ProductStockEvent {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "product_id", length = 36, nullable = false)
    private String productId;

    @Column(name = "variant_id", length = 36)
    private String variantId;

    @Column(nullable = false)
    private int delta;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private StockEventSource source;

    @Column(name = "source_reference_id", length = 36)
    private String sourceReferenceId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public ProductStockEvent(String productId, String variantId, int delta,
                             StockEventSource source, String sourceReferenceId) {
        this.id = UUID.randomUUID().toString();
        this.productId = productId;
        this.variantId = variantId;
        this.delta = delta;
        this.source = source;
        this.sourceReferenceId = sourceReferenceId;
        this.createdAt = LocalDateTime.now();
    }
}

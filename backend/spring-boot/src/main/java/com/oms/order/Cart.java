package com.oms.order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "cart")
public class Cart {

    @Id
    @Column(length = 36)
    private String id;

    @PrePersist
    private void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }

    @Column(name = "customer_id", length = 36, nullable = false)
    private String customerId;

    @Column(name = "product_id", length = 36, nullable = false)
    private String productId;

    @Column(name = "order_id", length = 36)
    private String orderId;

    @Column(name = "variant_id", length = 36)
    private String variantId;

    private int price;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    private String note;

    @Column(name = "quantity")
    private int quantity = 1;

    @Column(name = "voucher_application_id", length = 36, unique = true)
    private String voucherApplicationId;
}

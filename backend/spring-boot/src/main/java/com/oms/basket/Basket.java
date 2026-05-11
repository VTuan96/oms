package com.oms.basket;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "basket")
@Getter
@Setter
public class Basket {

    @Id
    @Column(length = 36)
    private String id;

    @PrePersist
    private void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }

    @Column(name = "product_id", length = 36, nullable = false)
    private String productId;

    @Column(name = "user_id", length = 36, nullable = false)
    private String userId;

    @Column(name = "variant_id", length = 36)
    private String variantId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private int quantity = 1;

    @Column(nullable = false)
    private int price;

    @Column(name = "voucher_application_id", length = 36, unique = true)
    private String voucherApplicationId;
}

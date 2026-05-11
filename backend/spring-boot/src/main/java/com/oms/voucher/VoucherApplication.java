package com.oms.voucher;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "voucher_application")
@Getter
@Setter
public class VoucherApplication {

    @Id
    @Column(length = 36)
    private String id;

    @PrePersist
    private void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }

    // Snapshot fields — immutable after creation
    @Column(nullable = false)
    private String voucherCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VoucherType voucherType;

    @Enumerated(EnumType.STRING)
    private DiscountType discountType;

    private Integer discountValue;
    private Integer discountAmount;

    @Column(name = "free_product_id", length = 36)
    private String freeProductId;

    @Column(name = "free_variant_id", length = 36)
    private String freeVariantId;

    private Integer freeProductQuantity;

    @Column(nullable = false)
    private LocalDateTime appliedAt;

    private LocalDateTime reversedAt;

    // FK to basket item (nullable — null after order conversion)
    @Column(name = "basket_item_id", length = 36)
    private String basketItemId;

    // FK to the free basket item created by FREE_PRODUCT voucher
    @Column(name = "free_basket_item_id", length = 36)
    private String freeBasketItemId;

    // FK to cart item (set when basket converts to order)
    @Column(name = "cart_id", length = 36)
    private String cartItemId;
}

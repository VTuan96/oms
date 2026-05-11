package com.oms.voucher;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "voucher")
@Getter
@Setter
public class Voucher {

    @Id
    @Column(length = 36)
    private String id;

    @PrePersist
    private void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }

    @Column(unique = true, nullable = false)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VoucherType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VoucherStatus status = VoucherStatus.ACTIVE;

    private LocalDate validFrom;
    private LocalDate validUntil;

    @Enumerated(EnumType.STRING)
    private DiscountType discountType;

    private Integer discountValue;

    @Column(name = "free_product_id", length = 36)
    private String freeProductId;

    @Column(name = "free_variant_id", length = 36)
    private String freeVariantId;

    private Integer freeProductQuantity;

    /**
     * For deferred gift vouchers: the category of product the customer may choose.
     * Mutually exclusive with freeProductId:
     *   - Pre-selected gift: freeProductId != null, giftCategory == null
     *   - Deferred gift:     freeProductId == null, giftCategory != null
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "gift_category", nullable = true)
    private GiftCategory giftCategory;
}

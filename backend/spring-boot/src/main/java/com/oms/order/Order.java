package com.oms.order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "`order`")
public class Order {

    @Id
    @Column(length = 36)
    private String id;

    @PrePersist
    private void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }

    private int totalPrice;
    private int totalQuantity;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    private String note;

    @Column(name = "cancel_reason")
    private String cancelReason;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_point_status", length = 20)
    private OrderPointStatus orderPointStatus;

    @Column(name = "customer_id", length = 36, nullable = false)
    private String customerId;
}

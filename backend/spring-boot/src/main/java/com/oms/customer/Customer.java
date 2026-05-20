package com.oms.customer;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "customer")
public class Customer {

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
    private String phone;
    private String mail;
    private String address;

    @Enumerated(EnumType.STRING)
    private CustomerType type;

    @Column(name = "current_point")
    private int currentPoint;

    @Column(name = "lifetime_point")
    private int lifetimePoint;
}

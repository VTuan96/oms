package com.oms.customer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerResponse {
    private String id;
    private String name;
    private String mail;
    private String phone;
    private String address;
    private String type;
    private int currentPoint;
    private int lifetimePoint;
}

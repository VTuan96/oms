package com.oms.customer.dto;

import com.oms.customer.CustomerType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CustomerRequest {

    @NotBlank
    private String name;

    @Email
    private String mail;

    private String phone;

    private String address;

    @NotNull
    private CustomerType type;
}

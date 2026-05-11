package com.oms.user.dto;

import lombok.Data;

@Data
public class UpdateUserRequest {

    private Boolean active;
    private String name;
}

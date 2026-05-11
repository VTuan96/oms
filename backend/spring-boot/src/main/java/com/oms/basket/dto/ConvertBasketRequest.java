package com.oms.basket.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ConvertBasketRequest {

    private String customerId;

    private String note;

    private LocalDateTime date; // optional — backend defaults to LocalDateTime.now() if null
}

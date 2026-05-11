package com.oms.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiError {

    private int status;
    private String message;
    private String timestamp;
    private List<String> errors;

    public static ApiError of(int status, String message, List<String> errors) {
        return ApiError.builder()
                .status(status)
                .message(message)
                .timestamp(Instant.now().toString())
                .errors(errors)
                .build();
    }
}

package com.oms.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PagedResponse<T> {

    private List<T> data;
    private int page;
    private int size;
    private long total;

    public static <T> PagedResponse<T> of(List<T> data, int page, int size, long total) {
        return PagedResponse.<T>builder()
                .data(data)
                .page(page)
                .size(size)
                .total(total)
                .build();
    }
}

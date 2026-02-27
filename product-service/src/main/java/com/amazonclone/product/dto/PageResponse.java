package com.amazonclone.product.dto;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PageResponse<T> {
    private List<T> products;
    private int page;
    private int pages;
    private long total;
}

package com.amazonclone.product.event;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductCacheInvalidateEvent {
    private String productId;
    private String slug;
    private String action; // CREATE, UPDATE, DELETE
}

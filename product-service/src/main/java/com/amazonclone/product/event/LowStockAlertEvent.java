package com.amazonclone.product.event;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LowStockAlertEvent {
    private String productId;
    private String productName;
    private String vendorId;
    private int currentStock;
    private String type; // "low_stock" or "out_of_stock"
}

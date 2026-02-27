package com.amazonclone.notification.event;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LowStockAlertEvent {
    private String productId;
    private String productName;
    private String vendorId;
    private int currentStock;
    private String alertType; // LOW_STOCK or OUT_OF_STOCK
}

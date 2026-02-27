package com.amazonclone.notification.event;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class OrderCreatedEvent {
    private String orderId;
    private String userId;
    private String vendorId;
    private List<Item> items;
    private double totalPrice;
    private String createdAt;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Item {
        private String productId;
        private int quantity;
    }
}

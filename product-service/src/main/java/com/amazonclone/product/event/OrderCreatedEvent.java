package com.amazonclone.product.event;

import lombok.Data;
import java.util.List;

@Data
public class OrderCreatedEvent {
    private String orderId;
    private String userId;
    private String vendorId;
    private List<OrderItem> items;
    private double totalPrice;
    private String createdAt;

    @Data
    public static class OrderItem {
        private String productId;
        private int quantity;
    }
}

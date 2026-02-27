package com.amazonclone.order.model;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class OrderItem {
    private String productId;
    private String vendorId;
    private String name;
    private String image;
    private double price;
    private int qty;
}

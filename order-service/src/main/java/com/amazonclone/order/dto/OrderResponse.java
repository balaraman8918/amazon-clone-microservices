package com.amazonclone.order.dto;

import lombok.*;
import java.time.Instant;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderResponse {
    private String id;
    private String userId;
    private String vendorId;
    private List<OrderItemResponse> orderItems;
    private ShippingAddressResponse shippingAddress;
    private String paymentMethod;
    private PaymentResultResponse paymentResult;
    private double itemsPrice;
    private double taxPrice;
    private double shippingPrice;
    private double totalPrice;
    private String status;
    private Instant deliveredAt;
    private Instant createdAt;
    private Instant updatedAt;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderItemResponse {
        private String productId;
        private String name;
        private int qty;
        private double price;
        private String image;
        private String vendorId;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ShippingAddressResponse {
        private String fullName;
        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String postalCode;
        private String country;
        private String phone;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaymentResultResponse {
        private String status;
        private String transactionId;
        private Instant paidAt;
    }
}

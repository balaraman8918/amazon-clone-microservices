package com.amazonclone.order.model;

import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
@Document(collection = "orders")
public class Order {
    @Id private String id;
    private String userId;
    private String vendorId;
    private List<OrderItem> orderItems;
    private ShippingAddress shippingAddress;
    @Builder.Default private String paymentMethod = "MockPay";
    private PaymentResult paymentResult;
    private double itemsPrice;
    @Builder.Default private double taxPrice = 0;
    @Builder.Default private double shippingPrice = 0;
    private double totalPrice;
    @Builder.Default private OrderStatus status = OrderStatus.PENDING;
    private Instant deliveredAt;
    @CreatedDate private Instant createdAt;
    @LastModifiedDate private Instant updatedAt;
}

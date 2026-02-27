package com.amazonclone.notification.model;

import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
@Document(collection = "notifications")
public class Notification {
    @Id private String id;
    private String type;           // ORDER_CREATED, PAYMENT_PROCESSED, LOW_STOCK
    private String recipientId;    // userId or vendorId
    private String recipientType;  // USER, VENDOR, ADMIN
    private String title;
    private String message;
    private String referenceId;    // orderId or productId
    @Builder.Default private boolean isRead = false;
    @CreatedDate private Instant createdAt;
}

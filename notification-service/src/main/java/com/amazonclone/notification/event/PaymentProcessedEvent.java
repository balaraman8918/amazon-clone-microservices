package com.amazonclone.notification.event;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentProcessedEvent {
    private String orderId;
    private String userId;
    private String vendorId;
    private double amount;
    private String transactionId;
    private String paidAt;
}

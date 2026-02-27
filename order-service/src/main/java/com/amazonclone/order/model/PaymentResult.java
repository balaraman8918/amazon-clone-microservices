package com.amazonclone.order.model;

import lombok.*;
import java.time.Instant;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentResult {
    private String status;
    private String transactionId;
    private Instant paidAt;
}

package com.amazonclone.notification.consumer;

import com.amazonclone.notification.event.PaymentProcessedEvent;
import com.amazonclone.notification.model.Notification;
import com.amazonclone.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentProcessedConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "payment-processed", groupId = "notification-service-group")
    public void handlePaymentProcessed(PaymentProcessedEvent event) {
        log.info("Received payment-processed event: orderId={} amount={}",
                event.getOrderId(), event.getAmount());

        // Notify customer of successful payment
        notificationService.save(Notification.builder()
                .type("PAYMENT_PROCESSED")
                .recipientId(event.getUserId())
                .recipientType("USER")
                .title("Payment Successful")
                .message(String.format("Payment of $%.2f for order #%s was successful. Txn: %s",
                        event.getAmount(), event.getOrderId(), event.getTransactionId()))
                .referenceId(event.getOrderId())
                .build());

        // Notify vendor that payment was received
        notificationService.save(Notification.builder()
                .type("PAYMENT_PROCESSED")
                .recipientId(event.getVendorId())
                .recipientType("vendor")
                .title("Payment Received")
                .message(String.format("Payment of $%.2f received for order #%s",
                        event.getAmount(), event.getOrderId()))
                .referenceId(event.getOrderId())
                .build());
    }
}

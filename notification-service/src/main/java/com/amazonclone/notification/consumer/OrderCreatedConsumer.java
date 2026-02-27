package com.amazonclone.notification.consumer;

import com.amazonclone.notification.event.OrderCreatedEvent;
import com.amazonclone.notification.model.Notification;
import com.amazonclone.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "order-created", groupId = "notification-service-group")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received order-created event: orderId={}, vendorId={}",
                event.getOrderId(), event.getVendorId());

        // Notify customer
        notificationService.save(Notification.builder()
                .type("ORDER_CREATED")
                .recipientId(event.getUserId())
                .recipientType("USER")
                .title("Order Placed Successfully")
                .message(String.format("Your order #%s has been placed. Total: $%.2f",
                        event.getOrderId(), event.getTotalPrice()))
                .referenceId(event.getOrderId())
                .build());

        // Notify vendor
        notificationService.save(Notification.builder()
                .type("ORDER_CREATED")
                .recipientId(event.getVendorId())
                .recipientType("vendor")
                .title("New Order Received")
                .message(String.format("You have a new order #%s worth $%.2f",
                        event.getOrderId(), event.getTotalPrice()))
                .referenceId(event.getOrderId())
                .build());
    }
}

package com.amazonclone.notification.consumer;

import com.amazonclone.notification.event.LowStockAlertEvent;
import com.amazonclone.notification.model.Notification;
import com.amazonclone.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LowStockConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "low-stock-alert", groupId = "notification-service-group")
    public void handleLowStock(LowStockAlertEvent event) {
        log.info("Received low-stock-alert: product={} stock={} type={}",
                event.getProductName(), event.getCurrentStock(), event.getAlertType());

        boolean isOutOfStock = "OUT_OF_STOCK".equals(event.getAlertType());

        String title = isOutOfStock
                ? "Product Out of Stock!"
                : "Low Stock Warning";

        String message = isOutOfStock
                ? String.format("'%s' is now OUT OF STOCK. Please restock immediately.",
                        event.getProductName())
                : String.format("'%s' is running low. Only %d unit(s) remaining.",
                        event.getProductName(), event.getCurrentStock());

        // Notify vendor about their product stock
        notificationService.save(Notification.builder()
                .type("LOW_STOCK")
                .recipientId(event.getVendorId())
                .recipientType("vendor")
                .title(title)
                .message(message)
                .referenceId(event.getProductId())
                .build());
    }
}

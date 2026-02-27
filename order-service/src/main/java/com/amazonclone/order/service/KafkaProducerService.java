package com.amazonclone.order.service;

import com.amazonclone.order.event.OrderCreatedEvent;
import com.amazonclone.order.event.PaymentProcessedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishOrderCreated(OrderCreatedEvent event) {
        log.info("Publishing order-created event for orderId={}", event.getOrderId());
        kafkaTemplate.send("order-created", event.getOrderId(), event);
    }

    public void publishPaymentProcessed(String orderId, String userId, String vendorId,
                                        double amount, String transactionId) {
        PaymentProcessedEvent event = PaymentProcessedEvent.builder()
                .orderId(orderId)
                .userId(userId)
                .vendorId(vendorId)
                .amount(amount)
                .transactionId(transactionId)
                .paidAt(Instant.now().toString())
                .build();
        log.info("Publishing payment-processed event for orderId={}", orderId);
        kafkaTemplate.send("payment-processed", orderId, event);
    }
}

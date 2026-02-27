package com.amazonclone.product.service;

import com.amazonclone.product.event.*;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishCacheInvalidate(ProductCacheInvalidateEvent event) {
        kafkaTemplate.send("product-cache-invalidate", event.getProductId(), event);
    }

    public void publishLowStockAlert(LowStockAlertEvent event) {
        kafkaTemplate.send("low-stock-alert", event.getVendorId(), event);
    }
}

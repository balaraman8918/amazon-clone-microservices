package com.amazonclone.product.service;

import com.amazonclone.product.event.*;
import com.amazonclone.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final ProductRepository productRepository;
    private final KafkaProducerService kafkaProducerService;
    private final CacheManager cacheManager;

    @KafkaListener(topics = "order-created", groupId = "product-service-group")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Order created event: orderId={}", event.getOrderId());
        for (OrderCreatedEvent.OrderItem item : event.getItems()) {
            productRepository.findById(item.getProductId()).ifPresent(product -> {
                int newStock = Math.max(0, product.getCountInStock() - item.getQuantity());
                product.setCountInStock(newStock);
                productRepository.save(product);

                if (newStock == 0) {
                    kafkaProducerService.publishLowStockAlert(LowStockAlertEvent.builder()
                        .productId(product.getId()).productName(product.getName())
                        .vendorId(product.getVendorId()).currentStock(0)
                        .type("out_of_stock").build());
                } else if (newStock <= 5) {
                    kafkaProducerService.publishLowStockAlert(LowStockAlertEvent.builder()
                        .productId(product.getId()).productName(product.getName())
                        .vendorId(product.getVendorId()).currentStock(newStock)
                        .type("low_stock").build());
                }
            });
        }
    }

    @KafkaListener(topics = "product-cache-invalidate", groupId = "product-cache-group")
    public void handleCacheInvalidate(ProductCacheInvalidateEvent event) {
        log.info("Cache invalidate: action={} slug={}", event.getAction(), event.getSlug());
        var productsCache = cacheManager.getCache("products");
        var slugCache = cacheManager.getCache("product-slug");
        var featuredCache = cacheManager.getCache("featured-products");
        var dealCache = cacheManager.getCache("deal-products");
        if (productsCache != null)  productsCache.clear();
        if (featuredCache != null)  featuredCache.clear();
        if (dealCache != null)      dealCache.clear();
        if (slugCache != null && event.getSlug() != null) slugCache.evict(event.getSlug());
    }
}

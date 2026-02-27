package com.amazonclone.vendor.client.fallback;

import com.amazonclone.vendor.client.OrderServiceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;

@Slf4j
@Component
public class OrderServiceFallbackFactory implements FallbackFactory<OrderServiceClient> {

    @Override
    public OrderServiceClient create(Throwable cause) {
        log.error("[Circuit Breaker] order-service unavailable: {}", cause.getMessage());
        return (page, limit) -> {
            log.warn("[Fallback] getVendorOrders() returning empty — order-service is down");
            return Map.of("orders", Collections.emptyList(), "total", 0);
        };
    }
}

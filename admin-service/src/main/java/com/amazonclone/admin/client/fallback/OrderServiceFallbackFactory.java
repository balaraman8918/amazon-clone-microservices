package com.amazonclone.admin.client.fallback;

import com.amazonclone.admin.client.OrderServiceClient;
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
        return new OrderServiceClient() {
            @Override
            public Map<String, Object> getAllOrders(int page, int limit) {
                log.warn("[Fallback] getAllOrders() returning empty — order-service is down");
                return Map.of("orders", Collections.emptyList(), "total", 0);
            }

            @Override
            public Object updateOrderStatus(String id, Map<String, String> body) {
                log.warn("[Fallback] updateOrderStatus({}) — order-service is down", id);
                return Map.of("message", "Order service temporarily unavailable");
            }
        };
    }
}

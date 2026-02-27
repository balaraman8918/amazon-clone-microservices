package com.amazonclone.admin.client.fallback;

import com.amazonclone.admin.client.ProductServiceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;

@Slf4j
@Component
public class ProductServiceFallbackFactory implements FallbackFactory<ProductServiceClient> {

    @Override
    public ProductServiceClient create(Throwable cause) {
        log.error("[Circuit Breaker] product-service unavailable: {}", cause.getMessage());
        return (page, limit) -> {
            log.warn("[Fallback] getAllProducts() returning empty — product-service is down");
            return Map.of("products", Collections.emptyList(), "total", 0);
        };
    }
}

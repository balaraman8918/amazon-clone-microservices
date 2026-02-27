package com.amazonclone.vendor.client.fallback;

import com.amazonclone.vendor.client.ProductServiceClient;
import com.amazonclone.vendor.dto.ProductResponse;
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
        return new ProductServiceClient() {
            @Override
            public Map<String, Object> getVendorProducts(int page, int limit) {
                log.warn("[Fallback] getVendorProducts() returning empty — product-service is down");
                return Map.of("products", Collections.emptyList(), "total", 0);
            }

            @Override
            public ProductResponse getProductById(String id) {
                log.warn("[Fallback] getProductById({}) returning null — product-service is down", id);
                return null;
            }
        };
    }
}

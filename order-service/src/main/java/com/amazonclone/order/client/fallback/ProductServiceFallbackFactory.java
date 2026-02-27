package com.amazonclone.order.client.fallback;

import com.amazonclone.order.client.ProductServiceClient;
import com.amazonclone.order.dto.ProductResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ProductServiceFallbackFactory implements FallbackFactory<ProductServiceClient> {

    @Override
    public ProductServiceClient create(Throwable cause) {
        log.error("[Circuit Breaker] product-service unavailable: {}", cause.getMessage());
        return productId -> {
            log.warn("[Fallback] getProductById({}) returning null — product-service is down", productId);
            return null;
        };
    }
}

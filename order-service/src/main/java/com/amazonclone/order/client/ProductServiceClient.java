package com.amazonclone.order.client;

import com.amazonclone.order.client.fallback.ProductServiceFallbackFactory;
import com.amazonclone.order.dto.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", contextId = "orderProductClient", fallbackFactory = ProductServiceFallbackFactory.class)
public interface ProductServiceClient {

    @GetMapping("/api/products/{id}")
    ProductResponse getProductById(@PathVariable("id") String id);
}

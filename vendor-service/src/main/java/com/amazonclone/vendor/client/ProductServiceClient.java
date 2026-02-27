package com.amazonclone.vendor.client;

import com.amazonclone.vendor.client.fallback.ProductServiceFallbackFactory;
import com.amazonclone.vendor.dto.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "product-service", contextId = "vendorProductClient", fallbackFactory = ProductServiceFallbackFactory.class)
public interface ProductServiceClient {

    @GetMapping("/api/products/vendor")
    Map<String, Object> getVendorProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit);

    @GetMapping("/api/products/{id}")
    ProductResponse getProductById(@PathVariable("id") String id);
}

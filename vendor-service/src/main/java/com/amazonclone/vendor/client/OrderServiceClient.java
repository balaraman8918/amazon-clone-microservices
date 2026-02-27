package com.amazonclone.vendor.client;

import com.amazonclone.vendor.client.fallback.OrderServiceFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "order-service", contextId = "vendorOrderClient", fallbackFactory = OrderServiceFallbackFactory.class)
public interface OrderServiceClient {

    @GetMapping("/api/orders/vendor")
    Map<String, Object> getVendorOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit);
}

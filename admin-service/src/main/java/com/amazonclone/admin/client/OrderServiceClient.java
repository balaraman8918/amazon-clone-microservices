package com.amazonclone.admin.client;

import com.amazonclone.admin.client.fallback.OrderServiceFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "order-service", contextId = "adminOrderClient", fallbackFactory = OrderServiceFallbackFactory.class)
public interface OrderServiceClient {

    @GetMapping("/api/orders/admin")
    Map<String, Object> getAllOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit);

    @PutMapping("/api/orders/{id}/status")
    Object updateOrderStatus(@PathVariable("id") String id,
                             @RequestBody Map<String, String> body);
}

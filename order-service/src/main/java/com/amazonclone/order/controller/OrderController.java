package com.amazonclone.order.controller;

import com.amazonclone.order.dto.CreateOrderRequest;
import com.amazonclone.order.dto.OrderResponse;
import com.amazonclone.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // POST /api/orders — create order(s) (one per vendor)
    @PostMapping
    public ResponseEntity<?> createOrder(@Valid @RequestBody CreateOrderRequest request,
                                         HttpServletRequest httpRequest) {
        String userId = httpRequest.getHeader("X-User-Id");
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Unauthorized"));

        List<OrderResponse> orders = orderService.createOrders(request, userId);
        // Return single order if only one vendor, else return list
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orders.size() == 1 ? orders.get(0) : orders);
    }

    // GET /api/orders/myorders — logged-in user's orders
    @GetMapping("/myorders")
    public ResponseEntity<?> getMyOrders(HttpServletRequest httpRequest) {
        String userId = httpRequest.getHeader("X-User-Id");
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Unauthorized"));
        return ResponseEntity.ok(orderService.getMyOrders(userId));
    }

    // GET /api/orders/vendor — vendor orders (called by vendor-service via Feign, also directly)
    @GetMapping("/vendor")
    public ResponseEntity<?> getVendorOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest httpRequest) {
        String userId = httpRequest.getHeader("X-User-Id");
        String role = httpRequest.getHeader("X-User-Role");
        if (userId == null || (!"vendor".equals(role) && !"admin".equals(role))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied"));
        }
        return ResponseEntity.ok(orderService.getVendorOrders(userId, page, limit));
    }

    // GET /api/orders/admin — admin: all orders
    @GetMapping("/admin")
    public ResponseEntity<?> getAllOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest httpRequest) {
        String role = httpRequest.getHeader("X-User-Role");
        if (!"admin".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied"));
        }
        return ResponseEntity.ok(orderService.getAllOrders(page, limit));
    }

    // GET /api/orders/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable String id,
                                          HttpServletRequest httpRequest) {
        String userId = httpRequest.getHeader("X-User-Id");
        String role = httpRequest.getHeader("X-User-Role");
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Unauthorized"));
        return ResponseEntity.ok(orderService.getOrderById(id, userId, role));
    }

    // PUT /api/orders/{id}/pay — mock payment
    @PutMapping("/{id}/pay")
    public ResponseEntity<?> payOrder(@PathVariable String id,
                                      HttpServletRequest httpRequest) {
        String userId = httpRequest.getHeader("X-User-Id");
        String role = httpRequest.getHeader("X-User-Role");
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Unauthorized"));
        return ResponseEntity.ok(orderService.payOrder(id, userId, role));
    }

    // PUT /api/orders/{id}/status — admin/vendor update status
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable String id,
                                          @RequestBody Map<String, String> body,
                                          HttpServletRequest httpRequest) {
        String role = httpRequest.getHeader("X-User-Role");
        String status = body.get("status");
        if (status == null) return ResponseEntity.badRequest()
                .body(Map.of("message", "status field required"));
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status, role));
    }
}

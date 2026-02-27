package com.amazonclone.vendor.controller;

import com.amazonclone.vendor.service.VendorService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/vendor")
@RequiredArgsConstructor
public class VendorController {

    private final VendorService vendorService;

    // ─── Vendor must be authenticated ────────────────────────────────────────

    private ResponseEntity<?> forbiddenIfNotVendor(String role) {
        if (!"vendor".equals(role) && !"admin".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied: vendor role required"));
        }
        return null;
    }

    // GET /api/vendor/stats
    @GetMapping("/stats")
    public ResponseEntity<?> getStats(HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        String userId = req.getHeader("X-User-Id");
        ResponseEntity<?> guard = forbiddenIfNotVendor(role);
        if (guard != null) return guard;
        return ResponseEntity.ok(vendorService.getVendorStats(userId));
    }

    // GET /api/vendor/products
    @GetMapping("/products")
    public ResponseEntity<?> getProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        ResponseEntity<?> guard = forbiddenIfNotVendor(role);
        if (guard != null) return guard;
        return ResponseEntity.ok(vendorService.getVendorProducts(page, limit));
    }

    // GET /api/vendor/orders
    @GetMapping("/orders")
    public ResponseEntity<?> getOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        ResponseEntity<?> guard = forbiddenIfNotVendor(role);
        if (guard != null) return guard;
        return ResponseEntity.ok(vendorService.getVendorOrders(page, limit));
    }

    // GET /api/vendor/profile
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        ResponseEntity<?> guard = forbiddenIfNotVendor(role);
        if (guard != null) return guard;
        return ResponseEntity.ok(vendorService.getVendorProfile());
    }

    // GET /api/vendor/vendors — list all vendors (admin/vendor mgmt)
    @GetMapping("/vendors")
    public ResponseEntity<?> getAllVendors(HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        if (!"admin".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Admin access required"));
        }
        return ResponseEntity.ok(vendorService.getAllVendors());
    }

    // PUT /api/vendor/vendors/{id}/approve
    @PutMapping("/vendors/{id}/approve")
    public ResponseEntity<?> approveVendor(@PathVariable String id, HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        if (!"admin".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Admin access required"));
        }
        return ResponseEntity.ok(vendorService.approveVendor(id));
    }

    // PUT /api/vendor/vendors/{id}/toggle
    @PutMapping("/vendors/{id}/toggle")
    public ResponseEntity<?> toggleVendor(@PathVariable String id, HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        if (!"admin".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Admin access required"));
        }
        return ResponseEntity.ok(vendorService.toggleVendor(id));
    }
}

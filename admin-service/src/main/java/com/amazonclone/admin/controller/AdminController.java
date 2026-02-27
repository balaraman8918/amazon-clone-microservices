package com.amazonclone.admin.controller;

import com.amazonclone.admin.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    private ResponseEntity<?> forbiddenIfNotAdmin(String role) {
        if (!"admin".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Admin access required"));
        }
        return null;
    }

    // GET /api/admin/stats
    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats(HttpServletRequest req) {
        ResponseEntity<?> guard = forbiddenIfNotAdmin(req.getHeader("X-User-Role"));
        if (guard != null) return guard;
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    // ─── User Management ──────────────────────────────────────────────────────

    // GET /api/admin/users
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(HttpServletRequest req) {
        ResponseEntity<?> guard = forbiddenIfNotAdmin(req.getHeader("X-User-Role"));
        if (guard != null) return guard;
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // PUT /api/admin/users/{id}/role
    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable String id,
                                            @RequestBody Map<String, String> body,
                                            HttpServletRequest req) {
        ResponseEntity<?> guard = forbiddenIfNotAdmin(req.getHeader("X-User-Role"));
        if (guard != null) return guard;
        String role = body.get("role");
        if (role == null) return ResponseEntity.badRequest()
                .body(Map.of("message", "role field required"));
        return ResponseEntity.ok(adminService.updateUserRole(id, role));
    }

    // DELETE /api/admin/users/{id}
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable String id, HttpServletRequest req) {
        ResponseEntity<?> guard = forbiddenIfNotAdmin(req.getHeader("X-User-Role"));
        if (guard != null) return guard;
        adminService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    }

    // ─── Vendor Management ────────────────────────────────────────────────────

    // GET /api/admin/vendors
    @GetMapping("/vendors")
    public ResponseEntity<?> getAllVendors(HttpServletRequest req) {
        ResponseEntity<?> guard = forbiddenIfNotAdmin(req.getHeader("X-User-Role"));
        if (guard != null) return guard;
        return ResponseEntity.ok(adminService.getAllVendors());
    }

    // PUT /api/admin/vendors/{id}/approve
    @PutMapping("/vendors/{id}/approve")
    public ResponseEntity<?> approveVendor(@PathVariable String id, HttpServletRequest req) {
        ResponseEntity<?> guard = forbiddenIfNotAdmin(req.getHeader("X-User-Role"));
        if (guard != null) return guard;
        return ResponseEntity.ok(adminService.approveVendor(id));
    }

    // PUT /api/admin/vendors/{id}/toggle
    @PutMapping("/vendors/{id}/toggle")
    public ResponseEntity<?> toggleVendor(@PathVariable String id, HttpServletRequest req) {
        ResponseEntity<?> guard = forbiddenIfNotAdmin(req.getHeader("X-User-Role"));
        if (guard != null) return guard;
        return ResponseEntity.ok(adminService.toggleVendor(id));
    }

    // ─── Product Management ───────────────────────────────────────────────────

    // GET /api/admin/products
    @GetMapping("/products")
    public ResponseEntity<?> getAllProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest req) {
        ResponseEntity<?> guard = forbiddenIfNotAdmin(req.getHeader("X-User-Role"));
        if (guard != null) return guard;
        return ResponseEntity.ok(adminService.getAllProducts(page, limit));
    }

    // ─── Order Management ─────────────────────────────────────────────────────

    // GET /api/admin/orders
    @GetMapping("/orders")
    public ResponseEntity<?> getAllOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest req) {
        ResponseEntity<?> guard = forbiddenIfNotAdmin(req.getHeader("X-User-Role"));
        if (guard != null) return guard;
        return ResponseEntity.ok(adminService.getAllOrders(page, limit));
    }

    // PUT /api/admin/orders/{id}/status
    @PutMapping("/orders/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable String id,
                                               @RequestBody Map<String, String> body,
                                               HttpServletRequest req) {
        ResponseEntity<?> guard = forbiddenIfNotAdmin(req.getHeader("X-User-Role"));
        if (guard != null) return guard;
        String status = body.get("status");
        if (status == null) return ResponseEntity.badRequest()
                .body(Map.of("message", "status field required"));
        return ResponseEntity.ok(adminService.updateOrderStatus(id, status));
    }
}

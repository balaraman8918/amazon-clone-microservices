package com.amazonclone.auth.controller;

import com.amazonclone.auth.model.Address;
import com.amazonclone.auth.model.User;
import com.amazonclone.auth.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ─── User Profile ─────────────────────────────────────────────────────────

    @GetMapping("/profile")
    public ResponseEntity<User> getProfile(@RequestHeader("X-User-Id") String userId) {
        User user = userService.getProfile(userId);
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/profile")
    public ResponseEntity<User> updateProfile(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody Map<String, String> updates) {
        User user = userService.updateProfile(userId, updates);
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }

    // ─── Addresses ────────────────────────────────────────────────────────────

    @GetMapping("/addresses")
    public ResponseEntity<List<Address>> getAddresses(@RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(userService.getAddresses(userId));
    }

    @PostMapping("/addresses")
    public ResponseEntity<List<Address>> addAddress(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody Address address) {
        return ResponseEntity.ok(userService.addAddress(userId, address));
    }

    @PutMapping("/addresses/{id}")
    public ResponseEntity<List<Address>> updateAddress(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String id,
            @RequestBody Address address) {
        return ResponseEntity.ok(userService.updateAddress(userId, id, address));
    }

    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<List<Address>> deleteAddress(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String id) {
        return ResponseEntity.ok(userService.deleteAddress(userId, id));
    }

    // ─── Admin Endpoints (called by admin-service via Feign) ─────────────────

    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllUsers(HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        if (!"admin".equals(role)) return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Admin access required"));
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/vendors")
    public ResponseEntity<?> getAllVendors(HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        if (!"admin".equals(role)) return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Admin access required"));
        return ResponseEntity.ok(userService.getAllVendors());
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<?> updateUserRole(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        if (!"admin".equals(role)) return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Admin access required"));
        String newRole = body.get("role");
        if (newRole == null) return ResponseEntity.badRequest()
                .body(Map.of("message", "role field required"));
        return ResponseEntity.ok(userService.updateUserRole(id, newRole));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable String id, HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        if (!"admin".equals(role)) return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Admin access required"));
        userService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "User deleted"));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveVendor(@PathVariable String id, HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        if (!"admin".equals(role)) return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Admin access required"));
        return ResponseEntity.ok(userService.approveVendor(id));
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<?> toggleVendor(@PathVariable String id, HttpServletRequest req) {
        String role = req.getHeader("X-User-Role");
        if (!"admin".equals(role)) return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Admin access required"));
        return ResponseEntity.ok(userService.toggleVendorActive(id));
    }
}

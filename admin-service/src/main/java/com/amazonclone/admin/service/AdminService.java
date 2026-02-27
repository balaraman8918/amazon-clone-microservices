package com.amazonclone.admin.service;

import com.amazonclone.admin.client.AuthServiceClient;
import com.amazonclone.admin.client.OrderServiceClient;
import com.amazonclone.admin.client.ProductServiceClient;
import com.amazonclone.admin.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final AuthServiceClient authServiceClient;
    private final ProductServiceClient productServiceClient;
    private final OrderServiceClient orderServiceClient;

    // ─── Dashboard Stats ──────────────────────────────────────────────────────

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        try {
            List<UserResponse> users = authServiceClient.getAllUsers();
            stats.put("totalUsers", users.size());
            long vendorCount = users.stream()
                    .filter(u -> "vendor".equals(u.getRole())).count();
            stats.put("totalVendors", vendorCount);
        } catch (Exception e) {
            log.warn("Failed to fetch users: {}", e.getMessage());
            stats.put("totalUsers", 0);
            stats.put("totalVendors", 0);
        }

        try {
            Map<String, Object> products = productServiceClient.getAllProducts(1, 1);
            stats.put("totalProducts", products.getOrDefault("total", 0));
        } catch (Exception e) {
            log.warn("Failed to fetch products: {}", e.getMessage());
            stats.put("totalProducts", 0);
        }

        try {
            Map<String, Object> orders = orderServiceClient.getAllOrders(1, 1);
            stats.put("totalOrders", orders.getOrDefault("total", 0));
        } catch (Exception e) {
            log.warn("Failed to fetch orders: {}", e.getMessage());
            stats.put("totalOrders", 0);
        }

        return stats;
    }

    // ─── User Management ──────────────────────────────────────────────────────

    public List<UserResponse> getAllUsers() {
        return authServiceClient.getAllUsers();
    }

    public UserResponse updateUserRole(String userId, String role) {
        return authServiceClient.updateUserRole(userId, Map.of("role", role));
    }

    public void deleteUser(String userId) {
        authServiceClient.deleteUser(userId);
    }

    // ─── Vendor Management ────────────────────────────────────────────────────

    public List<UserResponse> getAllVendors() {
        return authServiceClient.getAllVendors();
    }

    public UserResponse approveVendor(String vendorId) {
        return authServiceClient.approveVendor(vendorId);
    }

    public UserResponse toggleVendor(String vendorId) {
        return authServiceClient.toggleVendor(vendorId);
    }

    // ─── Product Management ───────────────────────────────────────────────────

    public Map<String, Object> getAllProducts(int page, int limit) {
        return productServiceClient.getAllProducts(page, limit);
    }

    // ─── Order Management ─────────────────────────────────────────────────────

    public Map<String, Object> getAllOrders(int page, int limit) {
        return orderServiceClient.getAllOrders(page, limit);
    }

    public Object updateOrderStatus(String orderId, String status) {
        return orderServiceClient.updateOrderStatus(orderId, Map.of("status", status));
    }
}

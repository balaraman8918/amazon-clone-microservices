package com.amazonclone.vendor.service;

import com.amazonclone.vendor.client.AuthServiceClient;
import com.amazonclone.vendor.client.OrderServiceClient;
import com.amazonclone.vendor.client.ProductServiceClient;
import com.amazonclone.vendor.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class VendorService {

    private final AuthServiceClient authServiceClient;
    private final ProductServiceClient productServiceClient;
    private final OrderServiceClient orderServiceClient;

    public Map<String, Object> getVendorStats(String vendorId) {
        Map<String, Object> stats = new HashMap<>();

        try {
            Map<String, Object> productsPage = productServiceClient.getVendorProducts(1, 1000);
            List<?> products = (List<?>) productsPage.getOrDefault("products", Collections.emptyList());
            stats.put("totalProducts", products.size());
        } catch (Exception e) {
            log.warn("Failed to fetch vendor products: {}", e.getMessage());
            stats.put("totalProducts", 0);
        }

        try {
            Map<String, Object> ordersPage = orderServiceClient.getVendorOrders(1, 1000);
            List<?> orders = (List<?>) ordersPage.getOrDefault("orders", Collections.emptyList());
            stats.put("totalOrders", orders.size());
            stats.put("recentOrders", orders.size() > 5 ? orders.subList(0, 5) : orders);
        } catch (Exception e) {
            log.warn("Failed to fetch vendor orders: {}", e.getMessage());
            stats.put("totalOrders", 0);
            stats.put("recentOrders", Collections.emptyList());
        }

        return stats;
    }

    public Map<String, Object> getVendorProducts(int page, int limit) {
        return productServiceClient.getVendorProducts(page, limit);
    }

    public Map<String, Object> getVendorOrders(int page, int limit) {
        return orderServiceClient.getVendorOrders(page, limit);
    }

    public UserResponse getVendorProfile() {
        return authServiceClient.getMyProfile();
    }

    public List<UserResponse> getAllVendors() {
        return authServiceClient.getAllVendors();
    }

    public UserResponse approveVendor(String vendorId) {
        return authServiceClient.approveVendor(vendorId);
    }

    public UserResponse toggleVendor(String vendorId) {
        return authServiceClient.toggleVendor(vendorId);
    }
}

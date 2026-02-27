package com.amazonclone.admin.client;

import com.amazonclone.admin.client.fallback.AuthServiceFallbackFactory;
import com.amazonclone.admin.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = "auth-service", contextId = "adminAuthClient", fallbackFactory = AuthServiceFallbackFactory.class)
public interface AuthServiceClient {

    @GetMapping("/api/users/admin/all")
    List<UserResponse> getAllUsers();

    @PutMapping("/api/users/{id}/role")
    UserResponse updateUserRole(@PathVariable("id") String id,
                                @RequestBody Map<String, String> body);

    @DeleteMapping("/api/users/{id}")
    void deleteUser(@PathVariable("id") String id);

    @GetMapping("/api/users/vendors")
    List<UserResponse> getAllVendors();

    @PutMapping("/api/users/{id}/approve")
    UserResponse approveVendor(@PathVariable("id") String id);

    @PutMapping("/api/users/{id}/toggle")
    UserResponse toggleVendor(@PathVariable("id") String id);
}

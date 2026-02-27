package com.amazonclone.vendor.client;

import com.amazonclone.vendor.client.fallback.AuthServiceFallbackFactory;
import com.amazonclone.vendor.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "auth-service", contextId = "vendorAuthClient", fallbackFactory = AuthServiceFallbackFactory.class)
public interface AuthServiceClient {

    @GetMapping("/api/users/profile")
    UserResponse getMyProfile();

    @GetMapping("/api/users/vendors")
    List<UserResponse> getAllVendors();

    @PutMapping("/api/users/{id}/approve")
    UserResponse approveVendor(@PathVariable("id") String id);

    @PutMapping("/api/users/{id}/toggle")
    UserResponse toggleVendor(@PathVariable("id") String id);
}

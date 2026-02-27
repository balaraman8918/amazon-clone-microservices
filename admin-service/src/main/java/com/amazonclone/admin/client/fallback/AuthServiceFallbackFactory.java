package com.amazonclone.admin.client.fallback;

import com.amazonclone.admin.client.AuthServiceClient;
import com.amazonclone.admin.dto.UserResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class AuthServiceFallbackFactory implements FallbackFactory<AuthServiceClient> {

    @Override
    public AuthServiceClient create(Throwable cause) {
        log.error("[Circuit Breaker] auth-service unavailable: {}", cause.getMessage());
        return new AuthServiceClient() {
            @Override
            public List<UserResponse> getAllUsers() {
                log.warn("[Fallback] getAllUsers() returning empty — auth-service is down");
                return Collections.emptyList();
            }

            @Override
            public UserResponse updateUserRole(String id, Map<String, String> body) {
                log.warn("[Fallback] updateUserRole({}) — auth-service is down", id);
                return null;
            }

            @Override
            public void deleteUser(String id) {
                log.warn("[Fallback] deleteUser({}) — auth-service is down", id);
            }

            @Override
            public List<UserResponse> getAllVendors() {
                log.warn("[Fallback] getAllVendors() returning empty — auth-service is down");
                return Collections.emptyList();
            }

            @Override
            public UserResponse approveVendor(String id) {
                log.warn("[Fallback] approveVendor({}) — auth-service is down", id);
                return null;
            }

            @Override
            public UserResponse toggleVendor(String id) {
                log.warn("[Fallback] toggleVendor({}) — auth-service is down", id);
                return null;
            }
        };
    }
}

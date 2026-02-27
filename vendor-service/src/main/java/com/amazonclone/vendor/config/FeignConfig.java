package com.amazonclone.vendor.config;

import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                String userId = attrs.getRequest().getHeader("X-User-Id");
                String userRole = attrs.getRequest().getHeader("X-User-Role");
                if (userId != null) requestTemplate.header("X-User-Id", userId);
                if (userRole != null) requestTemplate.header("X-User-Role", userRole);
            }
        };
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return (methodKey, response) -> new RuntimeException(
                "Feign call failed: " + methodKey + " status=" + response.status());
    }
}

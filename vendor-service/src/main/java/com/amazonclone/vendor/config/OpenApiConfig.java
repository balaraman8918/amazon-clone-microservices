package com.amazonclone.vendor.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Vendor Service API",
                version = "v1",
                description = "Vendor dashboard: aggregates stats, products, orders, and profile by " +
                              "composing Auth, Product, and Order services via Feign (circuit breaker enabled)."
        ),
        servers = @Server(url = "http://localhost:8084", description = "Vendor Service (direct)")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}

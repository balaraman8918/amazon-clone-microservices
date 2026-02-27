package com.amazonclone.admin.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Admin Service API",
                version = "v1",
                description = "Platform administration: user management, vendor approvals, product oversight, " +
                              "and order monitoring. Aggregates data from Auth, Product, and Order services " +
                              "via Feign (circuit breaker enabled)."
        ),
        servers = @Server(url = "http://localhost:8085", description = "Admin Service (direct)")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}

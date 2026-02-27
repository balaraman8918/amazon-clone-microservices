package com.amazonclone.order.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Order Service API",
                version = "v1",
                description = "Manages order lifecycle: creation, payment processing, and status updates. " +
                              "Integrates with Product Service via Feign (circuit breaker enabled) " +
                              "and publishes OrderCreated / PaymentProcessed Kafka events."
        ),
        servers = @Server(url = "http://localhost:8083", description = "Order Service (direct)")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}

package com.amazonclone.notification.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Notification Service API",
                version = "v1",
                description = "Consumes Kafka events (order-created, payment-processed, low-stock-alert) " +
                              "and persists notifications. Provides query endpoints for notification history."
        ),
        servers = @Server(url = "http://localhost:8086", description = "Notification Service (direct)")
)
public class OpenApiConfig {
}

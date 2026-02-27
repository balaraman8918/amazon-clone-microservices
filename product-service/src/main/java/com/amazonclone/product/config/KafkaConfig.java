package com.amazonclone.product.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    @Bean public NewTopic orderCreatedTopic()     { return TopicBuilder.name("order-created").partitions(3).replicas(1).build(); }
    @Bean public NewTopic lowStockAlertTopic()    { return TopicBuilder.name("low-stock-alert").partitions(1).replicas(1).build(); }
    @Bean public NewTopic cacheInvalidateTopic()  { return TopicBuilder.name("product-cache-invalidate").partitions(1).replicas(1).build(); }
    @Bean public NewTopic paymentProcessedTopic() { return TopicBuilder.name("payment-processed").partitions(1).replicas(1).build(); }
}

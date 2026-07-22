package com.stockflow.inventory_service.messaging.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String STOCK_LOW_TOPIC = "stockflow.stock-low";
    public static final String STOCK_UPDATED_TOPIC = "stockflow.stock-updated";
    public static final String PURCHASE_ORDER_RECEIVED_TOPIC = "stockflow.purchase-order-received";

    @Bean
    public NewTopic stockLowTopic() {
        return buildTopic(STOCK_LOW_TOPIC);
    }

    @Bean
    public NewTopic stockUpdatedTopic() {
        return buildTopic(STOCK_UPDATED_TOPIC);
    }

    @Bean
    public NewTopic purchaseOrderReceivedTopic() {
        return buildTopic(PURCHASE_ORDER_RECEIVED_TOPIC);
    }

    private NewTopic buildTopic(String name) {
        return TopicBuilder.name(name)
                .partitions(3)
                .replicas(1)
                .build();
    }
}

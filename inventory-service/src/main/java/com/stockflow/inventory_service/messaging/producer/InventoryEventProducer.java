package com.stockflow.inventory_service.messaging.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.stockflow.inventory_service.messaging.config.KafkaTopicConfig;
import com.stockflow.inventory_service.messaging.event.StockLowEvent;
import com.stockflow.inventory_service.messaging.event.StockUpdatedEvent;

@Component
public class InventoryEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public InventoryEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishStockLow(StockLowEvent event) {
        publish(KafkaTopicConfig.STOCK_LOW_TOPIC, event.getProductId().toString(), event);
    }

    public void publishStockUpdated(StockUpdatedEvent event) {
        publish(KafkaTopicConfig.STOCK_UPDATED_TOPIC, event.getProductId().toString(), event);
    }

    private void publish(String topic, String key, Object event) {
        kafkaTemplate.send(topic, key, event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        System.err.println("Could not publish event: " + exception.getMessage());
                        return;
                    }
                    System.out.println(
                            "Published event to " + topic
                                    + " partition " + result.getRecordMetadata().partition()
                                    + " offset " + result.getRecordMetadata().offset());
                });
    }
}

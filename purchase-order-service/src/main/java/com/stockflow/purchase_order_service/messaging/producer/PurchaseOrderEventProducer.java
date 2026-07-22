package com.stockflow.purchase_order_service.messaging.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.stockflow.purchase_order_service.messaging.config.KafkaTopicConfig;
import com.stockflow.purchase_order_service.messaging.event.PurchaseOrderCreatedEvent;
import com.stockflow.purchase_order_service.messaging.event.PurchaseOrderReceivedEvent;

@Component
public class PurchaseOrderEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PurchaseOrderEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishCreated(PurchaseOrderCreatedEvent event) {
        publish(
                KafkaTopicConfig.PURCHASE_ORDER_CREATED_TOPIC,
                event.getPurchaseOrderId().toString(),
                event);
    }

    public void publishReceived(PurchaseOrderReceivedEvent event) {
        publish(
                KafkaTopicConfig.PURCHASE_ORDER_RECEIVED_TOPIC,
                event.getPurchaseOrderId().toString(),
                event);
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

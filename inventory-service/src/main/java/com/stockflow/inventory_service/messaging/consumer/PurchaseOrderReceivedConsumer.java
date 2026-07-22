package com.stockflow.inventory_service.messaging.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.stockflow.inventory_service.entity.ProcessedKafkaEvent;
import com.stockflow.inventory_service.messaging.config.KafkaTopicConfig;
import com.stockflow.inventory_service.messaging.event.PurchaseOrderReceivedEvent;
import com.stockflow.inventory_service.repository.ProcessedKafkaEventRepository;
import com.stockflow.inventory_service.service.InventoryService;

@Component
public class PurchaseOrderReceivedConsumer {

    private final ProcessedKafkaEventRepository processedEventRepository;
    private final InventoryService inventoryService;

    public PurchaseOrderReceivedConsumer(
            ProcessedKafkaEventRepository processedEventRepository,
            InventoryService inventoryService) {
        this.processedEventRepository = processedEventRepository;
        this.inventoryService = inventoryService;
    }

    @Transactional
    @KafkaListener(
            topics = KafkaTopicConfig.PURCHASE_ORDER_RECEIVED_TOPIC,
            groupId = "inventory-service-group")
    public void consume(PurchaseOrderReceivedEvent event) {
        if (event == null || event.getEventId() == null) {
            throw new IllegalArgumentException("Received purchase-order event must have an event ID");
        }
        if (processedEventRepository.existsById(event.getEventId())) {
            System.out.println("Duplicate event ignored: " + event.getEventId());
            return;
        }

        inventoryService.receivePurchaseOrder(event);
        processedEventRepository.save(new ProcessedKafkaEvent(event.getEventId(), event.getEventType()));
        System.out.println("Inventory Service processed " + event.getEventType()
                + " for purchase order " + event.getPurchaseOrderId());
    }
}

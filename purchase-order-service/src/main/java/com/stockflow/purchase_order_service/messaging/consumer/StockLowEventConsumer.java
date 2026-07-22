package com.stockflow.purchase_order_service.messaging.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.stockflow.purchase_order_service.entity.ProcessedKafkaEvent;
import com.stockflow.purchase_order_service.messaging.config.KafkaTopicConfig;
import com.stockflow.purchase_order_service.messaging.event.StockLowEvent;
import com.stockflow.purchase_order_service.repository.ProcessedKafkaEventRepository;
import com.stockflow.purchase_order_service.service.PurchaseOrderService;

@Component
public class StockLowEventConsumer {

    private final ProcessedKafkaEventRepository processedEventRepository;
    private final PurchaseOrderService purchaseOrderService;

    public StockLowEventConsumer(
            ProcessedKafkaEventRepository processedEventRepository,
            PurchaseOrderService purchaseOrderService) {
        this.processedEventRepository = processedEventRepository;
        this.purchaseOrderService = purchaseOrderService;
    }

    @Transactional
    @KafkaListener(
            topics = KafkaTopicConfig.STOCK_LOW_TOPIC,
            groupId = "purchase-order-service-group")
    public void consume(StockLowEvent event) {
        if (event == null || event.getEventId() == null) {
            throw new IllegalArgumentException("Stock-low event must have an event ID");
        }
        if (processedEventRepository.existsById(event.getEventId())) {
            System.out.println("Duplicate event ignored: " + event.getEventId());
            return;
        }

        purchaseOrderService.createFromStockLow(event);
        processedEventRepository.save(new ProcessedKafkaEvent(event.getEventId(), event.getEventType()));
        System.out.println("Purchase Order Service processed " + event.getEventType()
                + " for product " + event.getProductId());
    }
}

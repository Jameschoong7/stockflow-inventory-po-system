package com.stockflow.inventory_service.messaging.consumer;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.stockflow.inventory_service.entity.ProcessedKafkaEvent;
import com.stockflow.inventory_service.messaging.event.PurchaseOrderReceivedEvent;
import com.stockflow.inventory_service.repository.ProcessedKafkaEventRepository;
import com.stockflow.inventory_service.service.InventoryService;

@ExtendWith(MockitoExtension.class)
class PurchaseOrderReceivedConsumerTests {

    @Mock
    private ProcessedKafkaEventRepository processedEventRepository;

    @Mock
    private InventoryService inventoryService;

    private PurchaseOrderReceivedConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new PurchaseOrderReceivedConsumer(processedEventRepository, inventoryService);
    }

    @Test
    void processesANewEventAndRecordsItsId() {
        PurchaseOrderReceivedEvent event = event("event-1");

        consumer.consume(event);

        verify(inventoryService).receivePurchaseOrder(event);
        verify(processedEventRepository).save(org.mockito.ArgumentMatchers.any(ProcessedKafkaEvent.class));
    }

    @Test
    void ignoresAnAlreadyProcessedEvent() {
        PurchaseOrderReceivedEvent event = event("event-1");
        when(processedEventRepository.existsById("event-1")).thenReturn(true);

        consumer.consume(event);

        verify(inventoryService, never()).receivePurchaseOrder(event);
    }

    private PurchaseOrderReceivedEvent event(String eventId) {
        PurchaseOrderReceivedEvent event = new PurchaseOrderReceivedEvent();
        event.setEventId(eventId);
        event.setEventType("PURCHASE_ORDER_RECEIVED");
        event.setPurchaseOrderId(10L);
        return event;
    }
}

package com.stockflow.purchase_order_service.messaging.consumer;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.stockflow.purchase_order_service.entity.ProcessedKafkaEvent;
import com.stockflow.purchase_order_service.messaging.event.StockLowEvent;
import com.stockflow.purchase_order_service.repository.ProcessedKafkaEventRepository;
import com.stockflow.purchase_order_service.service.PurchaseOrderService;

@ExtendWith(MockitoExtension.class)
class StockLowEventConsumerTests {

    @Mock
    private ProcessedKafkaEventRepository processedEventRepository;

    @Mock
    private PurchaseOrderService purchaseOrderService;

    private StockLowEventConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new StockLowEventConsumer(processedEventRepository, purchaseOrderService);
    }

    @Test
    void processesANewEventAndRecordsItsId() {
        StockLowEvent event = event("event-1");

        consumer.consume(event);

        verify(purchaseOrderService).createFromStockLow(event);
        verify(processedEventRepository).save(org.mockito.ArgumentMatchers.any(ProcessedKafkaEvent.class));
    }

    @Test
    void ignoresAnAlreadyProcessedEvent() {
        StockLowEvent event = event("event-1");
        when(processedEventRepository.existsById("event-1")).thenReturn(true);

        consumer.consume(event);

        verify(purchaseOrderService, never()).createFromStockLow(event);
    }

    private StockLowEvent event(String eventId) {
        StockLowEvent event = new StockLowEvent();
        event.setEventId(eventId);
        event.setEventType("STOCK_LOW");
        event.setProductId(1L);
        event.setSuggestedOrderQuantity(50);
        return event;
    }
}

package com.stockflow.inventory_service.messaging;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JsonSerializer;

import com.stockflow.inventory_service.messaging.event.StockLowEvent;
import com.stockflow.inventory_service.messaging.event.StockUpdatedEvent;

class InventoryEventSerializationTests {

    private final JsonSerializer<Object> serializer = new JsonSerializer<>();

    @Test
    void serializesStockLowEventWithLocalDateTime() {
        StockLowEvent event = new StockLowEvent(1L, "A4 Paper", 15, 20, 50);

        assertContainsOccurredAt(serializer.serialize("stock-low", event));
    }

    @Test
    void serializesStockUpdatedEventWithLocalDateTime() {
        StockUpdatedEvent event = new StockUpdatedEvent(1L, 15, 65, "Purchase order received");

        assertContainsOccurredAt(serializer.serialize("stock-updated", event));
    }

    private void assertContainsOccurredAt(byte[] serializedEvent) {
        assertNotNull(serializedEvent);
        String json = new String(serializedEvent, StandardCharsets.UTF_8);
        assertTrue(json.contains("\"occurredAt\""));
    }
}

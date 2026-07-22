package com.stockflow.purchase_order_service.messaging;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JsonSerializer;

import com.stockflow.purchase_order_service.messaging.event.PurchaseOrderCreatedEvent;
import com.stockflow.purchase_order_service.messaging.event.PurchaseOrderCreatedItem;
import com.stockflow.purchase_order_service.messaging.event.PurchaseOrderReceivedEvent;
import com.stockflow.purchase_order_service.messaging.event.ReceivedOrderItem;

class PurchaseOrderEventSerializationTests {

    private final JsonSerializer<Object> serializer = new JsonSerializer<>();

    @Test
    void serializesCreatedEventWithLocalDateTime() {
        PurchaseOrderCreatedEvent event = new PurchaseOrderCreatedEvent(
                1L,
                1L,
                "CREATED",
                List.of(new PurchaseOrderCreatedItem(1L, 10)));

        assertContainsOccurredAt(serializer.serialize("purchase-order-created", event));
    }

    @Test
    void serializesReceivedEventWithLocalDateTime() {
        PurchaseOrderReceivedEvent event = new PurchaseOrderReceivedEvent(
                1L,
                List.of(new ReceivedOrderItem(1L, 10)));

        assertContainsOccurredAt(serializer.serialize("purchase-order-received", event));
    }

    private void assertContainsOccurredAt(byte[] serializedEvent) {
        assertNotNull(serializedEvent);
        String json = new String(serializedEvent, StandardCharsets.UTF_8);
        assertTrue(json.contains("\"occurredAt\""));
    }
}

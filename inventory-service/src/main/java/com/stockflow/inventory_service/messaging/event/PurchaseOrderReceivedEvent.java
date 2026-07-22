package com.stockflow.inventory_service.messaging.event;

import java.time.LocalDateTime;
import java.util.List;

public class PurchaseOrderReceivedEvent {

    private String eventId;
    private String eventType;
    private Long purchaseOrderId;
    private List<ReceivedOrderItem> items;
    private LocalDateTime occurredAt;

    public PurchaseOrderReceivedEvent() {
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Long getPurchaseOrderId() {
        return purchaseOrderId;
    }

    public void setPurchaseOrderId(Long purchaseOrderId) {
        this.purchaseOrderId = purchaseOrderId;
    }

    public List<ReceivedOrderItem> getItems() {
        return items;
    }

    public void setItems(List<ReceivedOrderItem> items) {
        this.items = items;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}

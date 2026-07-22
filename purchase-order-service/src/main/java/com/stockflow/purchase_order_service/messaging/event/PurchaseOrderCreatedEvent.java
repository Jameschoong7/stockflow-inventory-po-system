package com.stockflow.purchase_order_service.messaging.event;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class PurchaseOrderCreatedEvent {

    private String eventId;
    private String eventType;
    private Long purchaseOrderId;
    private Long supplierId;
    private String status;
    private List<PurchaseOrderCreatedItem> items;
    private LocalDateTime occurredAt;

    public PurchaseOrderCreatedEvent() {
    }

    public PurchaseOrderCreatedEvent(
            Long purchaseOrderId,
            Long supplierId,
            String status,
            List<PurchaseOrderCreatedItem> items) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = "PURCHASE_ORDER_CREATED";
        this.purchaseOrderId = purchaseOrderId;
        this.supplierId = supplierId;
        this.status = status;
        this.items = items;
        this.occurredAt = LocalDateTime.now();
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

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<PurchaseOrderCreatedItem> getItems() {
        return items;
    }

    public void setItems(List<PurchaseOrderCreatedItem> items) {
        this.items = items;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}

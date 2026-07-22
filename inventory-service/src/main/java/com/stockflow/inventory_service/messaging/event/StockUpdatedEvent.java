package com.stockflow.inventory_service.messaging.event;

import java.time.LocalDateTime;
import java.util.UUID;

public class StockUpdatedEvent {

    private String eventId;
    private String eventType;
    private Long productId;
    private int previousQuantity;
    private int newQuantity;
    private String reason;
    private LocalDateTime occurredAt;

    public StockUpdatedEvent() {
    }

    public StockUpdatedEvent(Long productId, int previousQuantity, int newQuantity, String reason) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = "STOCK_UPDATED";
        this.productId = productId;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.reason = reason;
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

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getPreviousQuantity() {
        return previousQuantity;
    }

    public void setPreviousQuantity(int previousQuantity) {
        this.previousQuantity = previousQuantity;
    }

    public int getNewQuantity() {
        return newQuantity;
    }

    public void setNewQuantity(int newQuantity) {
        this.newQuantity = newQuantity;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}

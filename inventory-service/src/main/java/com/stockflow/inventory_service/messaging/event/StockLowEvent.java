package com.stockflow.inventory_service.messaging.event;

import java.time.LocalDateTime;
import java.util.UUID;

public class StockLowEvent {

    private String eventId;
    private String eventType;
    private Long productId;
    private String productName;
    private int currentQuantity;
    private int reorderLevel;
    private int suggestedOrderQuantity;
    private LocalDateTime occurredAt;

    public StockLowEvent() {
    }

    public StockLowEvent(
            Long productId,
            String productName,
            int currentQuantity,
            int reorderLevel,
            int suggestedOrderQuantity) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = "STOCK_LOW";
        this.productId = productId;
        this.productName = productName;
        this.currentQuantity = currentQuantity;
        this.reorderLevel = reorderLevel;
        this.suggestedOrderQuantity = suggestedOrderQuantity;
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

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getCurrentQuantity() {
        return currentQuantity;
    }

    public void setCurrentQuantity(int currentQuantity) {
        this.currentQuantity = currentQuantity;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public int getSuggestedOrderQuantity() {
        return suggestedOrderQuantity;
    }

    public void setSuggestedOrderQuantity(int suggestedOrderQuantity) {
        this.suggestedOrderQuantity = suggestedOrderQuantity;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}

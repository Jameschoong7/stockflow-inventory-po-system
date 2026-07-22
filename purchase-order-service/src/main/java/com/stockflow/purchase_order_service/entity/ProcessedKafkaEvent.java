package com.stockflow.purchase_order_service.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class ProcessedKafkaEvent {

    @Id
    private String eventId;

    private String eventType;
    private LocalDateTime processedAt;

    protected ProcessedKafkaEvent() {
    }

    public ProcessedKafkaEvent(String eventId, String eventType) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.processedAt = LocalDateTime.now();
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }
}

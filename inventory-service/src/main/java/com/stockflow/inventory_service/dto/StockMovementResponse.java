package com.stockflow.inventory_service.dto;

import java.time.LocalDateTime;

import com.stockflow.inventory_service.entity.MovementType;

public class StockMovementResponse {

    private Long id;
    private MovementType type;
    private int quantity;
    private String reason;
    private LocalDateTime occurredAt;

    public StockMovementResponse(
            Long id,
            MovementType type,
            int quantity,
            String reason,
            LocalDateTime occurredAt) {
        this.id = id;
        this.type = type;
        this.quantity = quantity;
        this.reason = reason;
        this.occurredAt = occurredAt;
    }

    public Long getId() {
        return id;
    }

    public MovementType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}

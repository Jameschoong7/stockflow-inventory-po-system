package com.stockflow.inventory_service.service;

public class InventoryValidationException extends RuntimeException {

    public InventoryValidationException(String message) {
        super(message);
    }
}

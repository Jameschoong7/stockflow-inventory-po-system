package com.stockflow.inventory_service.service;

public class InventoryNotFoundException extends RuntimeException {

    public InventoryNotFoundException(Long id) {
        super("Inventory record " + id + " was not found");
    }
}

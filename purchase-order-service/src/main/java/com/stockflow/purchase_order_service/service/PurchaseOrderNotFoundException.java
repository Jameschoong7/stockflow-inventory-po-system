package com.stockflow.purchase_order_service.service;

public class PurchaseOrderNotFoundException extends RuntimeException {

    public PurchaseOrderNotFoundException(Long id) {
        super("Purchase order " + id + " was not found");
    }
}

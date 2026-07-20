package com.stock.supplier_service.service;

public class SupplierNotFoundException extends RuntimeException {

    public SupplierNotFoundException(Long id) {
        super("Supplier " + id + " was not found");
    }
}

package com.stock.supplier_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/health")
    public String health() {
        // TODO: Add supplier endpoints and supplier-product relationships.
        return "Supplier Service is running";
    }
}

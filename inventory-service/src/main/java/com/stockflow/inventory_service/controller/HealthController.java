package com.stockflow.inventory_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/health")
    public String health() {
        // TODO: Add inventory endpoints for stock records and stock movements.
        return "Inventory Service is running";
    }
}

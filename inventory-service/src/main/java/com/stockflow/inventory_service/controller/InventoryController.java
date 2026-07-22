package com.stockflow.inventory_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.stockflow.inventory_service.dto.CreateInventoryRequest;
import com.stockflow.inventory_service.dto.InventoryResponse;
import com.stockflow.inventory_service.dto.QuantityUpdateRequest;
import com.stockflow.inventory_service.dto.StockMovementRequest;
import com.stockflow.inventory_service.dto.StockMovementResponse;
import com.stockflow.inventory_service.service.InventoryService;

@RestController
@RequestMapping("/inventory")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryResponse createInventory(@RequestBody CreateInventoryRequest request) {
        return inventoryService.createInventory(request);
    }

    @GetMapping
    public List<InventoryResponse> getAllInventory() {
        return inventoryService.getAllInventory();
    }

    @GetMapping("/{id}")
    public InventoryResponse getInventoryById(@PathVariable Long id) {
        return inventoryService.getInventoryById(id);
    }

    @PutMapping("/{id}/quantity")
    public InventoryResponse updateQuantity(
            @PathVariable Long id,
            @RequestBody QuantityUpdateRequest request) {
        return inventoryService.updateQuantity(id, request);
    }

    @PostMapping("/{id}/movements")
    public InventoryResponse recordMovement(
            @PathVariable Long id,
            @RequestBody StockMovementRequest request) {
        return inventoryService.recordMovement(id, request);
    }

    @GetMapping("/{id}/movements")
    public List<StockMovementResponse> getMovements(@PathVariable Long id) {
        return inventoryService.getMovements(id);
    }
}

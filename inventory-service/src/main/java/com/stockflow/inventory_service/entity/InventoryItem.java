package com.stockflow.inventory_service.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

@Entity
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long productId;

    private int quantity;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "inventory_item_id", nullable = false)
    @OrderBy("occurredAt ASC")
    private List<StockMovement> movements = new ArrayList<>();

    protected InventoryItem() {
    }

    public InventoryItem(Long productId, int initialQuantity) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID is required");
        }
        if (initialQuantity < 0) {
            throw new IllegalArgumentException("Initial quantity cannot be negative");
        }

        this.productId = productId;
        this.quantity = initialQuantity;

        if (initialQuantity > 0) {
            movements.add(new StockMovement(MovementType.IN, initialQuantity, "Initial stock"));
        }
    }

    public void addStock(int amount, String reason) {
        requirePositiveAmount(amount);
        quantity += amount;
        movements.add(new StockMovement(MovementType.IN, amount, normaliseReason(reason, "Stock added")));
    }

    public void removeStock(int amount, String reason) {
        requirePositiveAmount(amount);
        if (amount > quantity) {
            throw new IllegalArgumentException("Not enough stock for this movement");
        }

        quantity -= amount;
        movements.add(new StockMovement(MovementType.OUT, amount, normaliseReason(reason, "Stock removed")));
    }

    public void adjustQuantity(int newQuantity, String reason) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        if (newQuantity == quantity) {
            return;
        }

        int difference = Math.abs(newQuantity - quantity);
        quantity = newQuantity;
        movements.add(new StockMovement(
                MovementType.ADJUSTMENT,
                difference,
                normaliseReason(reason, "Manual stock adjustment")));
    }

    private void requirePositiveAmount(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Movement quantity must be greater than zero");
        }
    }

    private String normaliseReason(String reason, String defaultReason) {
        return reason == null || reason.isBlank() ? defaultReason : reason.trim();
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public List<StockMovement> getMovements() {
        return Collections.unmodifiableList(movements);
    }
}

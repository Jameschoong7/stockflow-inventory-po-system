package com.stockflow.inventory_service.dto;

public class InventoryResponse {

    private Long id;
    private Long productId;
    private int quantity;
    private int reorderLevel;
    private boolean lowStock;

    public InventoryResponse(Long id, Long productId, int quantity, int reorderLevel, boolean lowStock) {
        this.id = id;
        this.productId = productId;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.lowStock = lowStock;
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

    public int getReorderLevel() {
        return reorderLevel;
    }

    public boolean isLowStock() {
        return lowStock;
    }
}

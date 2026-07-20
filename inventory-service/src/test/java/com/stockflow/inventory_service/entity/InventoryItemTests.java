package com.stockflow.inventory_service.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class InventoryItemTests {

    @Test
    void createsInitialStockMovement() {
        InventoryItem item = new InventoryItem(1L, 50);

        assertEquals(50, item.getQuantity());
        assertEquals(1, item.getMovements().size());
        assertEquals(MovementType.IN, item.getMovements().get(0).getType());
    }

    @Test
    void removesAvailableStock() {
        InventoryItem item = new InventoryItem(1L, 50);

        item.removeStock(35, "Department usage");

        assertEquals(15, item.getQuantity());
        assertEquals(MovementType.OUT, item.getMovements().get(1).getType());
    }

    @Test
    void rejectsMovementThatWouldMakeStockNegative() {
        InventoryItem item = new InventoryItem(1L, 10);

        assertThrows(IllegalArgumentException.class,
                () -> item.removeStock(11, "Invalid removal"));
        assertEquals(10, item.getQuantity());
    }

    @Test
    void recordsManualQuantityAdjustment() {
        InventoryItem item = new InventoryItem(1L, 50);

        item.adjustQuantity(45, "Stock count correction");

        assertEquals(45, item.getQuantity());
        assertEquals(MovementType.ADJUSTMENT, item.getMovements().get(1).getType());
        assertEquals(5, item.getMovements().get(1).getQuantity());
    }
}

package com.stockflow.purchase_order_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long supplierId;

    @Enumerated(EnumType.STRING)
    private PurchaseOrderStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime receivedAt;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderItem> items = new ArrayList<>();

    protected PurchaseOrder() {
    }

    public PurchaseOrder(Long supplierId) {
        if (supplierId == null) {
            throw new IllegalArgumentException("Supplier ID is required");
        }
        this.supplierId = supplierId;
        this.status = PurchaseOrderStatus.CREATED;
        this.createdAt = LocalDateTime.now();
    }

    public void addItem(Long productId, int quantity, BigDecimal unitPrice) {
        Set<Long> existingProductIds = new HashSet<>();
        for (PurchaseOrderItem item : items) {
            existingProductIds.add(item.getProductId());
        }
        if (existingProductIds.contains(productId)) {
            throw new IllegalArgumentException("A product can appear only once in a purchase order");
        }

        PurchaseOrderItem item = new PurchaseOrderItem(productId, quantity, unitPrice);
        item.setPurchaseOrder(this);
        items.add(item);
    }

    public void confirmItems() {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("A purchase order must contain at least one item");
        }
    }

    public void updateStatus(PurchaseOrderStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Status is required");
        }
        if (newStatus == PurchaseOrderStatus.RECEIVED) {
            throw new IllegalArgumentException("Use the receive endpoint to mark an order as received");
        }
        ensureNotFinal();

        if (status == PurchaseOrderStatus.CREATED
                && newStatus != PurchaseOrderStatus.ORDERED
                && newStatus != PurchaseOrderStatus.CANCELLED) {
            throw new IllegalArgumentException("A created order can only become ORDERED or CANCELLED");
        }
        if (status == PurchaseOrderStatus.ORDERED && newStatus != PurchaseOrderStatus.CANCELLED) {
            throw new IllegalArgumentException("An ordered purchase order can only be cancelled or received");
        }
        status = newStatus;
    }

    public void receive() {
        ensureNotFinal();
        if (status != PurchaseOrderStatus.ORDERED) {
            throw new IllegalArgumentException("Only an ORDERED purchase order can be received");
        }
        status = PurchaseOrderStatus.RECEIVED;
        receivedAt = LocalDateTime.now();
    }

    private void ensureNotFinal() {
        if (status == PurchaseOrderStatus.RECEIVED || status == PurchaseOrderStatus.CANCELLED) {
            throw new IllegalArgumentException("A " + status + " purchase order cannot be changed");
        }
    }

    public BigDecimal calculateTotalAmount() {
        return items.stream()
                .map(PurchaseOrderItem::calculateLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public PurchaseOrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public List<PurchaseOrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}

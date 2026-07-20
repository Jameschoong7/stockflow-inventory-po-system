# StockFlow Demo Flow

This document explains the planned Kafka event flow for the assignment demo.

## Minimum Kafka Events

### StockLowEvent

Published by Inventory Service when current stock is below the product reorder level.

Example fields:

```json
{
  "productId": 1,
  "productName": "A4 Paper",
  "currentQuantity": 15,
  "reorderLevel": 20
}
```

### PurchaseOrderCreatedEvent

Published by Purchase Order Service after it creates a purchase order.

Example fields:

```json
{
  "purchaseOrderId": 1001,
  "productId": 1,
  "quantity": 50,
  "status": "CREATED"
}
```

### PurchaseOrderReceivedEvent

Published by Purchase Order Service after staff marks ordered goods as received.

Example fields:

```json
{
  "purchaseOrderId": 1001,
  "productId": 1,
  "receivedQuantity": 50,
  "status": "RECEIVED"
}
```

### StockUpdatedEvent

Published by Inventory Service after stock quantity changes.

Example fields:

```json
{
  "productId": 1,
  "previousQuantity": 15,
  "newQuantity": 65,
  "reason": "PURCHASE_ORDER_RECEIVED"
}
```

## Demo Scenario

1. Create product `A4 Paper` with reorder level `20`.
2. Create inventory record with quantity `50`.
3. Reduce stock to `15`.
4. Inventory Service detects stock is below reorder level.
5. Inventory Service publishes `StockLowEvent`.
6. Purchase Order Service consumes `StockLowEvent` and creates a purchase order.
7. Staff marks the purchase order as received.
8. Purchase Order Service publishes `PurchaseOrderReceivedEvent`.
9. Inventory Service consumes the event and updates stock quantity.

## Why Kafka Is Useful Here

Kafka allows Inventory Service and Purchase Order Service to react to business events without being tightly connected. Inventory Service does not need to know exactly how purchase orders are created internally. It only publishes that stock is low.

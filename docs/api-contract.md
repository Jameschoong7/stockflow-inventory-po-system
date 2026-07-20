# StockFlow API Contract

This document lists the planned REST APIs for each StockFlow microservice.

## Product Service

Base URL: `http://localhost:8081`

Owner: Choong Jun Cheng

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/products` | Create a product |
| `GET` | `/products` | Get all products |
| `GET` | `/products/{id}` | Get one product by ID |
| `PUT` | `/products/{id}` | Update one product |
| `DELETE` | `/products/{id}` | Delete one product |
| `GET` | `/products/{id}/reorder-level` | Get product reorder level for inventory checks |

Example create/update body:

```json
{
  "name": "A4 Paper",
  "category": "Stationery",
  "unitPrice": 12.50,
  "reorderLevel": 20,
  "unit": "ream"
}
```

## Inventory Service

Base URL: `http://localhost:8082`

Owner: Boo Wei Jie

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/health` | Check whether the service is running |
| `POST` | `/inventory` | Create an inventory record for a product |
| `GET` | `/inventory` | Get all inventory records |
| `GET` | `/inventory/{id}` | Get one inventory record |
| `PUT` | `/inventory/{id}/quantity` | Set the current quantity and record an adjustment |
| `POST` | `/inventory/{id}/movements` | Record an `IN` or `OUT` stock movement |
| `GET` | `/inventory/{id}/movements` | Get the stock movement history |

Create inventory body:

```json
{
  "productId": 1,
  "quantity": 50
}
```

Stock movement body:

```json
{
  "type": "OUT",
  "quantity": 35,
  "reason": "Department usage"
}
```

Current behavior: Inventory Service calls Product Service by REST and reports `lowStock: true` when quantity is below the product reorder level. Kafka publishing of `StockLowEvent` is the next implementation slice.

## Supplier Service

Base URL: `http://localhost:8083`

Owner: Chee Mun Khei

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/health` | Check whether the service is running |
| `POST` | `/suppliers` | Create a supplier |
| `GET` | `/suppliers` | Get all suppliers |
| `GET` | `/suppliers/{id}` | Get one supplier |
| `GET` | `/suppliers/by-product/{productId}` | Find suppliers that provide a product |
| `PUT` | `/suppliers/{id}` | Update one supplier |
| `DELETE` | `/suppliers/{id}` | Delete one supplier |
| `POST` | `/suppliers/{id}/products` | Link a supplier to a product |
| `DELETE` | `/suppliers/{id}/products/{productId}` | Remove a supplier-product link |

Example create/update body:

```json
{
  "name": "PaperCo",
  "contactPerson": "Amy Tan",
  "email": "sales@paperco.test",
  "phone": "012-3456789",
  "address": "Kuala Lumpur"
}
```

Example link-product body:

```json
{
  "productId": 1
}
```

Supplier Service verifies the product through Product Service before creating the relationship.

## Purchase Order Service

Base URL: `http://localhost:8084`

Owner: Heng Wei Kee

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/health` | Check whether the service is running |
| `POST` | `/purchase-orders` | Create a purchase order |
| `GET` | `/purchase-orders` | Get all purchase orders |
| `GET` | `/purchase-orders/{id}` | Get one purchase order |
| `PUT` | `/purchase-orders/{id}/status` | Change a created order to `ORDERED` or cancel it |
| `POST` | `/purchase-orders/{id}/receive` | Record full receipt of an ordered purchase order |

Create purchase order body:

```json
{
  "supplierId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 10
    }
  ]
}
```

Update status body:

```json
{
  "status": "ORDERED"
}
```

Statuses are `CREATED`, `ORDERED`, `RECEIVED`, and `CANCELLED`. Creation verifies that the Supplier Service supplier provides every requested product, then copies each current unit price from Product Service into the order. Use the receive endpoint instead of the status endpoint to mark goods as received.

Kafka behavior remains planned: consume `StockLowEvent`, create a purchase order, and publish `PurchaseOrderReceivedEvent` after this REST workflow is stable.

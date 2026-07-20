# StockFlow Architecture Notes

StockFlow is built as four separate Spring Boot microservices. Each service owns one business area and has its own H2 database.

## What Is a Microservice Here?

A microservice is a small backend application with one clear responsibility. In this project:

- Product Service manages product details.
- Inventory Service manages stock quantity and stock movement.
- Supplier Service manages suppliers and supplier-product relationships.
- Purchase Order Service manages purchase orders and received goods.

This is different from a monolithic application, where all features are built inside one large app and usually share one database.

## Why Each Service Owns Its Own Database

Each microservice should control its own data so that its internal tables do not become tightly coupled to other services. For example, Inventory Service should not directly read the Product Service database table.

Instead:

- Inventory Service calls Product Service by REST when it needs product details or reorder level.
- Services publish Kafka events when important business actions happen.

This keeps the services independent and matches the microservices requirement in the assignment.

## REST API

REST API means one service exposes HTTP endpoints that another client or service can call.

Example:

```text
GET http://localhost:8081/products/1
```

This asks Product Service for product ID `1`.

## Spring Boot Layers

| Layer | Meaning in this project |
| --- | --- |
| Controller | Receives HTTP requests and returns HTTP responses |
| DTO | Defines the request/response data shape |
| Service | Contains business logic and coordinates the work |
| Repository | Talks to the database using Spring Data JPA |
| Entity | Java object mapped to a database table |

## H2 Database

H2 is a lightweight database that is easy to run for demos and assignments. This project uses file-based H2, so data can remain after the service restarts.

Example Product Service database path:

```text
product-service/data/product-db
```

## Kafka

Kafka is used for event-driven communication. Instead of one service constantly asking another service what changed, a service publishes an event when something important happens.

Example:

```text
Inventory Service publishes StockLowEvent
Purchase Order Service consumes StockLowEvent
```

This supports the demo flow where low stock automatically leads to a purchase order.

## DDD in This Project

Domain-Driven Design means organizing the code around business concepts.

Simple mapping for this project:

- Entity: `Product`, `InventoryItem`, `Supplier`, `PurchaseOrder`
- Value object: examples include `Money`, `Quantity`, or `Address` if needed later
- Aggregate: a main object that controls related data, such as `PurchaseOrder` with its order lines
- Repository: interface used to save/load aggregates or entities
- Domain service: business logic that does not naturally belong inside one entity
- Domain event: event that says something important happened, such as `StockLowEvent`

For the beginner version, we keep the code simple and only introduce extra DDD classes when they help the assignment.

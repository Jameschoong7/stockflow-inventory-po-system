# StockFlow Inventory and Purchase Order Management System

## Project Scope

StockFlow manages:

- product records
- stock quantity and stock movement
- supplier records
- purchase orders
- received goods

The system does not include delivery tracking, payment, invoice processing, courier tracking, or login.

## Services

| Service | Owner | Port | Main Responsibility |
| --- | --- | --- | --- |
| Product Service | Choong Jun Cheng | 8081 | Manage product details |
| Inventory Service | Boo Wei Jie | 8082 | Manage stock quantity and stock movement |
| Supplier Service | Chee Mun Khei | 8083 | Manage suppliers and supplier-product relationships |
| Purchase Order Service | Heng Wei Kee | 8084 | Manage purchase orders and received goods |

Kafka is planned to run on port `9092`.

## Technologies

- Java JDK 21 or above
- Spring Boot
- Spring Web
- Spring Data JPA
- H2 Database
- Apache Kafka
- Maven

## Repository Structure

```text
product-service/
inventory-service/
supplier-service/
purchase-order-service/
docs/
postman/
README.md
.gitignore
```

Each service is a separate Spring Boot project and owns its own database.

## Current Status

- Product Service: CRUD implemented
- Inventory Service: stock records, movements, low-stock detection, and Product REST lookup implemented
- Supplier Service: CRUD, contact value object, and supplier-product relationships implemented
- Purchase Order Service: order creation, status changes, goods receipt, and Product/Supplier REST lookups implemented

## Product Service Endpoints

Base URL:

```text
http://localhost:8081
```

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/products` | Create product |
| GET | `/products` | Get all products |
| GET | `/products/{id}` | Get product by ID |
| PUT | `/products/{id}` | Update product |
| DELETE | `/products/{id}` | Delete product |
| GET | `/products/{id}/reorder-level` | Get product reorder level |

Example request body:

```json
{
  "name": "A4 Paper",
  "category": "Stationery",
  "unitPrice": 12.50,
  "reorderLevel": 20,
  "unit": "ream"
}
```

## Run Product Service

```bash
cd product-service
mvn spring-boot:run
```

Test with curl:

```bash
curl -X POST http://localhost:8081/products \
  -H "Content-Type: application/json" \
  -d '{"name":"A4 Paper","category":"Stationery","unitPrice":12.50,"reorderLevel":20,"unit":"ream"}'

curl http://localhost:8081/products

curl http://localhost:8081/products/1/reorder-level
```

## Inventory Service

Inventory Service runs on `http://localhost:8082`. Product Service must also be running because Inventory uses its reorder-level endpoint.

```bash
cd inventory-service
mvn spring-boot:run
```

Create stock and reduce it from 50 to 15:

```bash
curl -X POST http://localhost:8082/inventory \
  -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":50}'

curl -X POST http://localhost:8082/inventory/1/movements \
  -H "Content-Type: application/json" \
  -d '{"type":"OUT","quantity":35,"reason":"Department usage"}'

curl http://localhost:8082/inventory/1/movements
```

The second response reports `"lowStock":true` when the Product Service reorder level is 20. Kafka event publishing is not implemented yet.

## Supplier Service

Supplier Service runs on `http://localhost:8083`. Product Service must be running when linking a product.

```bash
cd supplier-service
mvn spring-boot:run
```

Create a supplier and link product `1`:

```bash
curl -X POST http://localhost:8083/suppliers \
  -H "Content-Type: application/json" \
  -d '{"name":"PaperCo","contactPerson":"Amy Tan","email":"sales@paperco.test","phone":"012-3456789","address":"Kuala Lumpur"}'

curl -X POST http://localhost:8083/suppliers/1/products \
  -H "Content-Type: application/json" \
  -d '{"productId":1}'

curl http://localhost:8083/suppliers/by-product/1
```

## Purchase Order Service

Purchase Order Service runs on `http://localhost:8084`. Product and Supplier services must be running when an order is created.

```bash
cd purchase-order-service
mvn spring-boot:run
```

Create, order, and receive a purchase order:

```bash
curl -X POST http://localhost:8084/purchase-orders \
  -H "Content-Type: application/json" \
  -d '{"supplierId":1,"items":[{"productId":1,"quantity":10}]}'

curl -X PUT http://localhost:8084/purchase-orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status":"ORDERED"}'

curl -X POST http://localhost:8084/purchase-orders/1/receive
```

The order stores a unit-price snapshot. Receiving currently records full receipt; Kafka will later notify Inventory Service to increase stock.

## H2 Database

All four services use separate file-based H2 databases:

```text
jdbc:h2:file:./data/product-db
jdbc:h2:file:./data/inventory-db
jdbc:h2:file:./data/supplier-db
jdbc:h2:file:./data/purchase-order-db
```

H2 consoles:

```text
http://localhost:8081/h2-console
http://localhost:8082/h2-console
http://localhost:8083/h2-console
http://localhost:8084/h2-console
```

Username:

```text
sa
```

Password is blank.

## Service Health Checks

Run each service in its own terminal, then test:

```bash
curl http://localhost:8082/health
curl http://localhost:8083/health
curl http://localhost:8084/health
```

## Documentation

- `docs/api-contract.md`
- `docs/architecture-notes.md`
- `docs/demo-flow.md`
- `postman/StockFlow.postman_collection.json`

# StockFlow Inventory and Purchase Order Management System

## Project Video Presentation Link:
https://uowmalaysia-my.sharepoint.com/:f:/g/personal/0207101_student_uow_edu_my/IgAjzdXaTlJvSaKOAkHLyT4LAXgpS7OoJYmWSaLRvUkoSx0?e=fNaiSE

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

Kafka runs on port `9092`. Kafka UI runs on `http://localhost:8085`.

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
- Kafka: low-stock ordering and received-stock update flow implemented
- Simple UI: Product, Inventory, Supplier, and Purchase Order screens implemented

## Run the Simple UI

Start all four services first. For the complete automatic low-stock and goods-received flow, Kafka must also be running.

From the repository root, serve the static UI:

```bash
python3 -m http.server 3000 --directory stockflow-ui
```

Open:

```text
http://localhost:3000
```

The UI uses plain HTML, CSS, and JavaScript. It calls each service directly through its REST API, so there is no frontend build or npm installation step.

## Start Kafka

Install Docker Desktop or Docker Engine with the Compose plugin, then run from the repository root:

```bash
docker compose up -d
docker compose ps
```

Open Kafka UI at:

```text
http://localhost:8085
```

The Compose setup follows the lecturer's Lab 03 approach: one Apache Kafka broker in KRaft mode and one Kafka UI container. Stop them with:

```bash
docker compose down
```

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

The second response reports `"lowStock":true` and publishes `StockLowEvent` when stock crosses below reorder level 20. The demo reorder policy requests 50 replacement units.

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

The order stores a unit-price snapshot. Receiving publishes `PurchaseOrderReceivedEvent`, and Inventory Service consumes it to add the received quantities.

## Kafka Demo Flow

Start Kafka first, then run Product, Supplier, Inventory, and Purchase Order services in four terminals. Product `1`, supplier `1`, and inventory `1` must exist, and supplier `1` must provide product `1`.

Reduce inventory from 50 to 15:

```bash
curl -X POST http://localhost:8082/inventory/1/movements \
  -H "Content-Type: application/json" \
  -d '{"type":"OUT","quantity":35,"reason":"Department usage"}'
```

Inventory publishes `StockLowEvent`. Purchase Order consumes it and automatically creates a 50-unit order. Find the new order:

```bash
curl http://localhost:8084/purchase-orders
```

Use the returned order ID to mark it ordered and received:

```bash
curl -X PUT http://localhost:8084/purchase-orders/ORDER_ID/status \
  -H "Content-Type: application/json" \
  -d '{"status":"ORDERED"}'

curl -X POST http://localhost:8084/purchase-orders/ORDER_ID/receive
```

Inventory consumes the receipt event. Quantity becomes 65:

```bash
curl http://localhost:8082/inventory/1
```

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

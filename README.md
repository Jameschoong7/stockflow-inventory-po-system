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
- Inventory Service: skeleton only
- Supplier Service: skeleton only
- Purchase Order Service: skeleton only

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

## H2 Database

Product Service uses file-based H2:

```text
jdbc:h2:file:./data/product-db
```

H2 console:

```text
http://localhost:8081/h2-console
```

Username:

```text
sa
```

Password is blank.

## Other Service Health Checks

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

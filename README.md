# StockFlow Inventory and Purchase Order Management System

StockFlow is a university Software Engineering microservices project for inventory and purchase order management.

## Services

| Service | Owner | Port | Responsibility |
| --- | --- | --- | --- |
| Product Service | Choong Jun Cheng | 8081 | Product records, categories, prices, reorder levels, units |
| Inventory Service | Boo Wei Jie | 8082 | Stock quantity, stock movement, low-stock detection |
| Supplier Service | Chee Mun Khei | 8083 | Suppliers and supplier-product relationships |
| Purchase Order Service | Heng Wei Kee | 8084 | Purchase orders, status updates, received goods |

Kafka is planned on port `9092`.

## Current Implementation Status

- Product Service: implemented with Spring Web, Spring Data JPA, and file-based H2.
- Inventory Service: skeleton only with `/health`.
- Supplier Service: skeleton only with `/health`.
- Purchase Order Service: skeleton only with `/health`.

## Repository Structure

```text
stockflow-inventory-po-system/
  product-service/
  inventory-service/
  supplier-service/
  purchase-order-service/
  docs/
    api-contract.md
    architecture-notes.md
    demo-flow.md
  postman/
    StockFlow.postman_collection.json
  README.md
  .gitignore
```

Each service is a separate Spring Boot Maven project. The services do not share one database.

## Product Service API

Run from the Product Service folder:

```bash
cd product-service
mvn spring-boot:run
```

Create a product:

```bash
curl -X POST http://localhost:8081/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "A4 Paper",
    "category": "Stationery",
    "unitPrice": 12.50,
    "reorderLevel": 20,
    "unit": "ream"
  }'
```

Get all products:

```bash
curl http://localhost:8081/products
```

Get one product:

```bash
curl http://localhost:8081/products/1
```

Update one product:

```bash
curl -X PUT http://localhost:8081/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "A4 Paper",
    "category": "Office Supplies",
    "unitPrice": 13.00,
    "reorderLevel": 25,
    "unit": "ream"
  }'
```

Get reorder level:

```bash
curl http://localhost:8081/products/1/reorder-level
```

Delete a product:

```bash
curl -X DELETE http://localhost:8081/products/1
```

## H2 Database

Product Service uses a file-based H2 database at:

```text
product-service/data/product-db
```

The H2 console is available while the app is running:

```text
http://localhost:8081/h2-console
```

Use this JDBC URL:

```text
jdbc:h2:file:./data/product-db
```

Username:

```text
sa
```

Password is blank.

## Skeleton Service Health Checks

When each service is running, test the skeleton endpoints:

```bash
curl http://localhost:8082/health
curl http://localhost:8083/health
curl http://localhost:8084/health
```

These services are intentionally not fully implemented yet because they belong to other group members.

## Documentation

- API contract: `docs/api-contract.md`
- Architecture notes: `docs/architecture-notes.md`
- Kafka demo flow: `docs/demo-flow.md`
- Postman collection: `postman/StockFlow.postman_collection.json`

## Git Workflow

Initial commit:

```bash
git add .
git commit -m "Initial StockFlow microservices skeleton"
```

Push to a private GitHub repo:

```bash
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/stockflow-inventory-po-system.git
git push -u origin main
```

Suggested branches:

```bash
git checkout -b feature/product-service
git checkout -b feature/inventory-service
git checkout -b feature/supplier-service
git checkout -b feature/purchase-order-service
```

Suggested commit messages:

```text
Add Product Service CRUD endpoints
Add Inventory Service skeleton
Add Supplier Service skeleton
Add Purchase Order Service skeleton
Document StockFlow API contract
Document Kafka demo flow
```

Groupmate workflow:

1. Each member creates a branch for their service.
2. Each member changes only their service folder unless the team agrees.
3. Each member tests their service locally before opening a pull request.
4. The team reviews changes before merging into `main`.

## Important Scope Boundary

Do not add delivery tracking, courier tracking, payment, invoice processing, or login unless the assignment scope changes.

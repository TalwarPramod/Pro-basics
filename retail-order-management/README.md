# Retail Order Management System

A Spring Boot REST API for managing retail orders.

## Tech Stack
- Java 21
- Spring Boot 3.2.1
- Spring Data JPA
- H2 Database
- Maven
- Lombok
- SpringDoc OpenAPI (Swagger)

## Running the Application

```bash
cd retail-order-management
mvn spring-boot:run
```

## API Endpoints

- `GET /orders` - List all orders
- `POST /orders` - Create a new order
- `GET /orders/{id}` - Get order by ID

## Swagger UI
Access API documentation at: http://localhost:8080/swagger-ui.html

## H2 Console
Access database console at: http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:orderdb
- Username: sa
- Password: (leave empty)

## Sample Request (POST /orders)

```json
{
  "customerName": "Alice Williams",
  "totalAmount": 450.00,
  "orderDate": "2024-01-18"
}
```

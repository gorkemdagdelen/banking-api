# banking-api

Basic core banking REST API built with Java 25, Spring Boot 4, and PostgreSQL. Handles customers, accounts, deposits, withdrawals, and transfers.

## Stack

- Java 25
- Spring Boot 4.2.1 (Web, Data JPA, Validation)
- PostgreSQL
- Maven
- Springdoc OpenAPI (Swagger UI)
- JUnit 5 & Mockito

## Notes

- Tables and constraints (`CHECK`, `UNIQUE`, `FOREIGN KEY`) are defined manually in `src/main/resources/schema.sql`. Hibernate is set to `ddl-auto=validate`.
- Balances and amounts use `BigDecimal` / `NUMERIC(19,4)`.
- Deposits, withdrawals, and transfers use `PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`). Transfers lock accounts in ascending ID order to avoid deadlocks.
- DTOs are Java `record`s. Errors are handled in `GlobalExceptionHandler`.

## Endpoints

**Customers**
- `POST /api/v1/customers`
- `GET /api/v1/customers`
- `GET /api/v1/customers/{id}`
- `GET /api/v1/customers/{id}/accounts`
- `GET /api/v1/customers/{id}/transaction-summary`

**Accounts**
- `POST /api/v1/accounts`
- `GET /api/v1/accounts/{id}`
- `PATCH /api/v1/accounts/{id}/status`
- `POST /api/v1/accounts/{id}/deposit`
- `POST /api/v1/accounts/{id}/withdraw`
- `GET /api/v1/accounts/{id}/transactions`

**Transactions**
- `POST /api/v1/transactions/transfer`

## Running Locally

Create a PostgreSQL database (`banking_db`), check `src/main/resources/application.properties`, and set your password via the `DB_PASSWORD` environment variable:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/banking_db
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD:your_password}
```

Start the app:

```bash
./mvnw spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui/index.html`

Run tests:

```bash
./mvnw test
```

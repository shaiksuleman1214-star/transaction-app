# Transaction Management Application

Full-stack skill assessment application built with **Angular 19**, **Spring Boot 3**, and **H2**.

## Features

- JWT-based login/logout with route guards
- Transaction CRUD with pagination, sorting, search, status/type filters, and date range filters
- Report module with date/status filters, summary cards, Excel and PDF export
- Append-only transaction comment history for notes and audit context
- Reactive form validation (client + server)
- Session idle timeout (30 minutes)
- BCrypt password hashing

## Project Structure

```
backend/    Spring Boot REST API (port 8080)
frontend/   Angular SPA (default port 4200)
```

## Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 18+ and npm
- No external database required

## Database Setup

The backend now uses an in-memory H2 database, so no separate database installation is needed.

Default connection settings in `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:h2:mem:employee_db;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.username=sa
spring.datasource.password=
```

H2 console:

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:employee_db`
- Username: `sa`
- Password: blank

## Run Backend

```bash
cd backend
mvn spring-boot:run
```

Backend starts at `http://localhost:8080`.

Useful backend URLs:

- API base: `http://localhost:8080/api`
- H2 console: `http://localhost:8080/h2-console`

## Run Frontend

```bash
cd frontend
npm install
npm start
```

Frontend usually starts at `http://localhost:4200`.

If port `4200` is already in use, run:

```bash
cd frontend
npm start -- --port 4201
```

Then open `http://localhost:4201`.

## Demo Credentials

| Username | Password  | Role  |
|----------|-----------|-------|
| admin    | admin123  | ADMIN |
| user     | user123   | USER  |

## Role-Based Access

### ADMIN

- can create, edit, and delete transactions
- can append comments without overwriting earlier comments
- can export reports to Excel and PDF
- can view all transaction and report screens

### USER

- can view transactions and reports
- can append comments on transactions
- can export reports to Excel and PDF
- cannot create, edit, or delete transactions

## API Endpoints

### Auth
| Method | Endpoint           | Description |
|--------|--------------------|-------------|
| POST   | /api/auth/login    | Login       |
| POST   | /api/auth/logout   | Logout      |

### Transactions
| Method | Endpoint              | Description        |
|--------|-----------------------|--------------------|
| GET    | /api/transactions        | List with search and filters   |
| GET    | /api/transactions/{transactionId}   | Get by ID          |
| POST   | /api/transactions        | Create (ADMIN)     |
| PUT    | /api/transactions/{transactionId}   | Update (ADMIN)     |
| PATCH  | /api/transactions/{transactionId}/comments | Append comment    |
| DELETE | /api/transactions/{transactionId}   | Delete (ADMIN)     |

Query params for list: `page`, `size`, `sort`, `search`, `status`, `transactionType`, `fromDate`, `toDate`

### Reports
| Method | Endpoint                              | Description      |
|--------|---------------------------------------|------------------|
| GET    | /api/reports/transactions                | Filtered report  |
| GET    | /api/reports/transactions/summary        | Summary stats    |
| GET    | /api/reports/transactions/export/excel   | Excel download   |
| GET    | /api/reports/transactions/export/pdf     | PDF download     |

Query params: `fromDate`, `toDate`, `status`

## Transaction Data Model

Each transaction contains:

- `transactionId`
- `timestamp`
- `accountId`
- `status`
- `transactionType`
- `amount`
- `currencyCode`
- `merchantName`
- `comments`

### Enum Values

`TransactionStatus`

- `PENDING`
- `SUCCESS`
- `FAILED`
- `REVERSED`

`TransactionType`

- `DEBIT`
- `CREDIT`
- `REFUND`
- `TRANSFER`

## Sample Login

1. Start backend and frontend.
2. Open the frontend in your browser.
3. Login with one of the demo users:
   - `admin / admin123`
   - `user / user123`
4. Open the Transactions page.
5. Add, edit, delete, filter, and export transaction data.

## Sample Transaction Payload

```json
{
  "transactionId": "TXN-2001",
  "timestamp": "2026-08-20T12:00:00",
  "accountId": "ACC-1001",
  "status": "SUCCESS",
  "transactionType": "DEBIT",
  "amount": 1499.99,
  "currencyCode": "USD",
  "merchantName": "Amazon",
  "comments": "Approved by operations team"
}
```

## Run Tests

```bash
cd backend
mvn test
```

## Technology Stack

| Layer    | Technology                          |
|----------|-------------------------------------|
| Frontend | Angular 19, Angular Material        |
| Backend  | Spring Boot 3, Spring Security, JPA |
| Database | H2                                  |
| Auth     | JWT                                 |
| Export   | Apache POI (Excel), iText (PDF)     |

## AI Usage Log

See `AI_USAGE_LOG.md` for the documented AI/manual contribution split and implementation log.

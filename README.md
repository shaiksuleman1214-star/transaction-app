# Transaction Management Application

Full-stack skill assessment application built with **Angular 19**, **Spring Boot 3**, and **MySQL 8**.

## Features

- JWT-based login/logout with route guards
- Role-based access for ADMIN and USER
- Transaction CRUD with pagination, sorting, search, status/type filters, and date range filters
- Calendar date picker and time input for transaction timestamp
- Append-only comment history (both roles can append; existing comments are never overwritten)
- Report module with date/status filters, summary cards, Excel and PDF export
- Reactive form validation (client + server)
- Session idle timeout (30 minutes)
- BCrypt password hashing
- Backend unit/integration tests (JUnit + Mockito)
- Frontend unit tests (Jest)

## Project Structure

```
backend/    Spring Boot REST API (port 8080)
frontend/   Angular SPA (default port 4200)
```

## Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 18+ and npm
- MySQL 8+ (local install or Docker)

## Database Setup

The backend uses MySQL. Default credentials are in `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/transaction_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```

### Option A: Docker MySQL

```bash
docker run -d --name transaction-mysql \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=transaction_db \
  -p 3306:3306 \
  mysql:8.0
```

### Option B: Local MySQL

```sql
CREATE DATABASE IF NOT EXISTS transaction_db;
```

Ensure the `root` password matches `application.properties` (default: `root`).

Hibernate `ddl-auto=update` creates/updates tables on startup. Seed users and sample transactions are inserted automatically when the database is empty.

Unit tests use an in-memory H2 database (`backend/src/test/resources/application.properties`) so MySQL is not required to run `mvn test`.

## Run Backend

```bash
cd backend
mvn spring-boot:run
```

Backend starts at `http://localhost:8080`.

API base: `http://localhost:8080/api`

## Run Frontend

```bash
cd frontend
npm install
npm start
```

Frontend usually starts at `http://localhost:4200`.

If port `4200` is already in use:

```bash
cd frontend
npm start -- --port 4201
```

Then open `http://localhost:4201`.

## Run Tests

### Backend

```bash
cd backend
mvn test
```

### Frontend (Jest)

```bash
cd frontend
npm test
npm run test:coverage
```

## Demo Credentials

| Username | Password  | Role  |
|----------|-----------|-------|
| admin    | admin123  | ADMIN |
| user     | user123   | USER  |

## Role-Based Access

### ADMIN

- can create, edit, and delete transactions
- can append comments (history is preserved)
- can export reports to Excel and PDF
- can view all transaction and report screens

### USER

- can view transactions and reports
- can append comments on transactions
- can export reports to Excel and PDF
- cannot create, edit, or delete transactions

## API Endpoints

### Auth

| Method | Endpoint         | Description |
|--------|------------------|-------------|
| POST   | /api/auth/login  | Login       |
| POST   | /api/auth/logout | Logout      |

### Transactions

| Method | Endpoint                                   | Description              |
|--------|--------------------------------------------|--------------------------|
| GET    | /api/transactions                          | List with search/filters |
| GET    | /api/transactions/{transactionId}          | Get by ID                |
| POST   | /api/transactions                          | Create (ADMIN)           |
| PUT    | /api/transactions/{transactionId}          | Update (ADMIN)           |
| PATCH  | /api/transactions/{transactionId}/comments | Append comment           |
| DELETE | /api/transactions/{transactionId}          | Delete (ADMIN)           |

Query params for list: `page`, `size`, `sort`, `search`, `status`, `transactionType`, `fromDate`, `toDate`

### Reports

| Method | Endpoint                               | Description    |
|--------|----------------------------------------|----------------|
| GET    | /api/reports/transactions              | Filtered report|
| GET    | /api/reports/transactions/summary      | Summary stats  |
| GET    | /api/reports/transactions/export/excel | Excel download |
| GET    | /api/reports/transactions/export/pdf   | PDF download   |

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
- `comments` (collection / ordered list of strings)

Create and update accept an optional `comment` field. That value is **appended** to the comments collection; it does not replace existing comments.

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

## Sample Walkthrough

1. Start MySQL, then backend and frontend.
2. Open the frontend in your browser.
3. Login with one of the demo users:
   - `admin / admin123` for full CRUD
   - `user / user123` for view, comments, and exports
4. On Transactions, filter by status/type/date range and search.
5. As ADMIN, add or edit a transaction using the calendar date and time inputs.
6. As USER or ADMIN, append comments without overwriting history.
7. On Reports, filter data and export Excel/PDF.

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
  "comment": "Approved by operations team"
}
```

## Technology Stack

| Layer    | Technology                                      |
|----------|-------------------------------------------------|
| Frontend | Angular 19, Angular Material, Jest              |
| Backend  | Spring Boot 3, Spring Security, JPA, JUnit      |
| Database | MySQL 8 (H2 for backend unit tests only)        |
| Auth     | JWT + BCrypt                                    |
| Export   | Apache POI (Excel), iText (PDF)                 |

## AI Usage Log

See `AI_USAGE_LOG.md` for the documented AI/manual contribution split and implementation log.

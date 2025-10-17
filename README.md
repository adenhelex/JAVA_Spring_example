# Banking System - Interview Demo

This is a banking system I built using Spring Boot 3.5.6 and Java 25. It's a full-stack application with REST APIs and a web frontend for managing customers, accounts, and transactions.

## What's This?

A demo banking application built for interview purposes. It covers the standard CRUD operations plus some banking-specific logic like deposits, withdrawals, and transfers between accounts.

**Tech stack:**
- Java 25
- Spring Boot 3.5.6
- H2 Database (in-memory, but easy to switch to PostgreSQL/MySQL)
- Maven for builds
- Lombok to cut down on boilerplate

## What It Does

The app handles basic banking operations:
- Create and manage customers
- Open different types of accounts (savings, checking, fixed deposit, business)
- Process transactions (deposits, withdrawals, transfers)
- Track transaction history
- Manage account statuses (active, inactive, frozen, closed)

**Architecture:**
Built with a standard layered approach - Controllers handle HTTP, Services have the business logic, and Repositories talk to the database. Pretty standard Spring Boot setup with JPA for persistence.

## Technology Stack

- **Java 25**
- **Spring Boot 3.5.6**
  - Spring Web
  - Spring Data JPA
  - Spring Boot Validation
  - Spring Boot DevTools
- **H2 Database** (In-Memory)
- **Lombok**
- **Maven**

## Project Structure

```
src/
├── main/
│   ├── java/com/interview/banking/
│   │   ├── controller/          # REST Controllers
│   │   │   ├── CustomerController.java
│   │   │   ├── AccountController.java
│   │   │   └── TransactionController.java
│   │   ├── service/             # Business Logic Layer
│   │   │   ├── CustomerService.java
│   │   │   ├── AccountService.java
│   │   │   └── TransactionService.java
│   │   ├── repository/          # Data Access Layer
│   │   │   ├── CustomerRepository.java
│   │   │   ├── AccountRepository.java
│   │   │   └── TransactionRepository.java
│   │   ├── model/               # Domain Entities
│   │   │   ├── Customer.java
│   │   │   ├── Account.java
│   │   │   └── Transaction.java
│   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── CustomerDTO.java
│   │   │   ├── AccountDTO.java
│   │   │   ├── TransactionDTO.java
│   │   │   └── TransferDTO.java
│   │   ├── exception/           # Custom Exceptions
│   │   │   ├── ResourceNotFoundException.java
│   │   │   ├── DuplicateResourceException.java
│   │   │   ├── InsufficientBalanceException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   └── InterviewBankingDemoApplication.java
│   └── resources/
│       ├── application.properties
│       └── application.yml
└── test/
    └── java/com/interview/banking/
        └── InterviewBankingDemoApplicationTests.java
```

## Running It

**Prerequisites:**
- Java 25 (or you can probably get away with Java 21+)
- Maven 3.6 or newer
- Whatever IDE you prefer

**Quick start:**

```bash
# Build it
mvn clean install

# Run it
mvn spring-boot:run
```

Then open http://localhost:8080 in your browser. There's a web UI now for easy testing.

**Database console:**
Go to http://localhost:8080/h2-console if you want to peek at the database directly.
- JDBC URL: `jdbc:h2:mem:bankingdb`
- Username: `sa`
- Password: (just leave it blank)

## API Endpoints

### Customer Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/customers` | Get all customers |
| GET | `/api/customers/{id}` | Get customer by ID |
| POST | `/api/customers` | Create new customer |
| PUT | `/api/customers/{id}` | Update customer |
| DELETE | `/api/customers/{id}` | Delete customer |

**Sample Customer Request:**
```json
{
  "firstName": "Sikarin",
  "lastName": "Kaewjutaniti",
  "email": "pem@example.com",
  "phoneNumber": "+1234567890",
  "address": "Bank"
}
```

### Account Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/accounts` | Get all accounts |
| GET | `/api/accounts/{id}` | Get account by ID |
| GET | `/api/accounts/account-number/{accountNumber}` | Get account by account number |
| GET | `/api/accounts/customer/{customerId}` | Get accounts by customer ID |
| POST | `/api/accounts` | Create new account |
| PATCH | `/api/accounts/{id}/status` | Update account status |
| DELETE | `/api/accounts/{id}` | Delete account |
| POST | `/api/accounts/{id}/deposit` | Deposit to account |
| POST | `/api/accounts/{id}/withdraw` | Withdraw from account |

**Sample Account Request:**
```json
{
  "accountType": "SAVINGS",
  "balance": 1000.00,
  "customerId": 1
}
```

**Account Types:** `SAVINGS`, `CHECKING`, `FIXED_DEPOSIT`, `BUSINESS`

**Account Status:** `ACTIVE`, `INACTIVE`, `FROZEN`, `CLOSED`

**Deposit/Withdrawal Request:**
```json
{
  "amount": 500.00
}
```

### Transaction Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/transactions` | Get all transactions |
| GET | `/api/transactions/{id}` | Get transaction by ID |
| GET | `/api/transactions/account/{accountId}` | Get transactions by account ID |
| GET | `/api/transactions/account/{accountId}/date-range` | Get transactions by date range |
| POST | `/api/transactions/deposit` | Create deposit transaction |
| POST | `/api/transactions/withdraw` | Create withdrawal transaction |
| POST | `/api/transactions/transfer` | Transfer between accounts |

**Sample Deposit/Withdrawal Request:**
```json
{
  "accountId": 1,
  "amount": 500.00,
  "description": "Monthly savings"
}
```

**Sample Transfer Request:**
```json
{
  "fromAccountNumber": "1234567890",
  "toAccountNumber": "0987654321",
  "amount": 500.00,
  "description": "Payment transfer"
}
```

## Quick API Tests

If you want to test via command line:

**Create a customer:**
```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","email":"john@test.com","phoneNumber":"+1234567890","address":"123 Main St"}'
```

**Open an account:**
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"accountType":"SAVINGS","balance":1000.00,"customerId":1}'
```

**Make a deposit:**
```bash
curl -X POST http://localhost:8080/api/transactions/deposit \
  -H "Content-Type: application/json" \
  -d '{"accountId":1,"amount":500.00,"description":"Test deposit"}'
```

Or just use the web UI - it's easier.

## Database Schema

### Customer Table
- id (Primary Key)
- firstName
- lastName
- email (Unique)
- phoneNumber
- address
- createdAt
- updatedAt

### Account Table
- id (Primary Key)
- accountNumber (Unique, Auto-generated)
- accountType (ENUM)
- balance (Decimal)
- customerId (Foreign Key)
- status (ENUM)
- createdAt
- updatedAt

### Transaction Table
- id (Primary Key)
- transactionReference (Unique, Auto-generated)
- accountId (Foreign Key)
- transactionType (ENUM)
- amount (Decimal)
- balanceAfter (Decimal)
- description
- transactionDate
- status (ENUM)

## How It Works

Some implementation details:
- Account numbers are auto-generated (10 digits)
- Transaction references are auto-generated (TXN + 12 characters)
- You can only deposit/withdraw from ACTIVE accounts
- Withdrawals check for sufficient balance
- Transfers require both accounts to be ACTIVE
- Can't delete accounts with money in them
- Email addresses must be unique (no duplicates)
- Input validation happens on the backend using Jakarta Bean Validation

**Error responses:**
- 404 - Can't find that resource
- 409 - Duplicate (like same email twice)
- 400 - Bad input or business rule violation
- 500 - Something went wrong on the server

## Switching Databases

Currently using H2 in-memory, which is fine for dev/testing. For production, just update `application.properties`:

**PostgreSQL:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/bankingdb
spring.datasource.username=postgres
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

**MySQL:**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bankingdb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

## TODO / Ideas

Things I might add later:
- Spring Security (authentication/authorization)
- Email notifications
- Better reporting/analytics
- Swagger docs
- More comprehensive tests
- Transaction limits
- Fraud detection hooks

## Notes

This is a demo project built for interview practice. The focus was on showing clean architecture, REST API design, and full-stack development with Spring Boot.

---

Built with Spring Boot 3.5.6 and Java 25



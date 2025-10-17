# Quick Start Guide

## What You Need

- Java 25 (Java 21+ should work too)
- Maven 3.6 or newer
- Any IDE you like

## Running the App

**Easy way** - Use the management script I made:

```bash
chmod +x banking.sh      # First time only
./banking.sh start       # Starts the app
./banking.sh status      # Check if it's running
./banking.sh logs        # See what's happening
./banking.sh stop        # Stop it
./banking.sh restart     # Restart (useful after code changes)
```

**Manual way:**

```bash
mvn clean install        # Build
mvn spring-boot:run      # Run
```

**Where to go:**
- Main UI: http://localhost:8080
- REST API: http://localhost:8080/api
- Database console: http://localhost:8080/h2-console
  - URL: `jdbc:h2:mem:bankingdb`
  - User: `sa`
  - Password: (leave blank)

**Stop it:**
```bash
lsof -ti:8080 | xargs kill -9     # Quick way
# Or just Ctrl+C if you see the logs
```

## Using the Web UI

Just open http://localhost:8080 in your browser. There's a simple UI for:
- Creating and managing customers
- Opening accounts
- Making deposits/withdrawals/transfers
- Viewing transaction history

The UI updates in real-time and shows notifications when things happen. Works on mobile too.

## API Testing (if you prefer command line)

### Customer Operations

#### Create a Customer
```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane.smith@example.com",
    "phoneNumber": "+1987654321",
    "address": "456 Oak Ave, Boston, MA 02101"
  }'
```

#### Get All Customers
```bash
curl -X GET http://localhost:8080/api/customers
```

#### Get Customer by ID
```bash
curl -X GET http://localhost:8080/api/customers/1
```

### Account Operations

#### Create an Account
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "accountType": "CHECKING",
    "balance": 500.00,
    "customerId": 1
  }'
```

**Account Types:** `SAVINGS`, `CHECKING`, `FIXED_DEPOSIT`, `BUSINESS`

#### Get Account Details
```bash
curl -X GET http://localhost:8080/api/accounts/1
```

#### Get Accounts by Customer
```bash
curl -X GET http://localhost:8080/api/accounts/customer/1
```

### Transaction Operations

#### Deposit
```bash
curl -X POST http://localhost:8080/api/transactions/deposit \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": 1,
    "amount": 250.00,
    "description": "Cash deposit"
  }'
```

#### Withdrawal
```bash
curl -X POST http://localhost:8080/api/transactions/withdraw \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": 1,
    "amount": 100.00,
    "description": "ATM withdrawal"
  }'
```

#### Transfer Between Accounts
```bash
curl -X POST http://localhost:8080/api/transactions/transfer \
  -H "Content-Type: application/json" \
  -d '{
    "fromAccountNumber": "0123456789",
    "toAccountNumber": "9876543210",
    "amount": 200.00,
    "description": "Payment transfer"
  }'
```

#### Get Transaction History
```bash
curl -X GET http://localhost:8080/api/transactions/account/1
```

## Project Structure

```
src/main/java/com/interview/banking/
├── controller/    # REST endpoints
├── service/       # Business logic
├── repository/    # Database stuff
├── model/         # Entities
├── dto/           # DTOs
└── exception/     # Error handling
```

Standard layered architecture - controllers handle HTTP, services have business logic, repositories talk to the database.

## What's Included

- Customer management (full CRUD)
- Different account types (savings, checking, etc.)
- Banking operations (deposit, withdraw, transfer)
- Transaction history
- Input validation
- Error handling

**Tech:**
Java 25, Spring Boot 3.5.6, JPA/Hibernate, H2 database, Lombok, Maven

## Database Setup

Using H2 in-memory by default. To switch to something persistent:

**PostgreSQL:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/bankingdb
spring.datasource.username=postgres
spring.datasource.password=yourpassword
```

**MySQL:**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bankingdb
spring.datasource.username=root
spring.datasource.password=yourpassword
```

## Common Issues

**Port 8080 already in use:**
```bash
lsof -ti:8080 | xargs kill -9
```

**Build problems:**
```bash
mvn clean install -U
```

**Lombok not working:**
Make sure annotation processing is enabled in your IDE and the Lombok plugin is installed.

## Notes

Check `README.md` for the full API documentation. The H2 console (http://localhost:8080/h2-console) is useful for seeing what's in the database.

This is a demo project showing Spring Boot patterns - layered architecture, REST APIs, JPA, validation, error handling, etc.


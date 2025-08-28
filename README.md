# Simple Ledger Application

A REST API-based ledger application built with Spring Boot that provides basic accounting functionality for recording money movements, viewing balances, and transaction history.

## 🚀 Features

- **Record Transactions**: Support for deposits and withdrawals
- **View Balance**: Get current account balance and transaction count
- **Transaction History**: Retrieve all transactions ordered by timestamp (most recent first)
- **Transaction Lookup**: Get specific transaction by ID
- **Input Validation**: Comprehensive validation for all inputs
- **Overdraft Protection**: Prevents withdrawals exceeding current balance
- **Thread Safety**: Concurrent operations supported with proper locking
- **Health Check**: Application health monitoring endpoint

## 📋 Prerequisites

- **Java 8** or higher
- **Maven 3.6+** for dependency management and building
- **No external database required** (uses in-memory storage)

## 🛠️ Technology Stack

- **Spring Boot 2.7.14** - Application framework
- **Spring Web** - REST API framework
- **Spring Validation** - Input validation
- **JUnit 4** - Testing framework
- **Maven** - Build and dependency management
- **Java 8** - Programming language

## 🏗️ Building and Running

### Clone the Repository
```bash
git clone <repository-url>
cd ledger
```

### Build the Application
```bash
mvn clean compile
```

### Run Tests
```bash
mvn test
```

### Start the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Alternative: Run as JAR
```bash
mvn clean package
java -jar target/ledger-1.0-SNAPSHOT.jar
```

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api/ledger
```

### Health Check
**GET** `/health`

Check if the application is running.

```bash
curl -X GET http://localhost:8080/api/ledger/health
```

**Response:**
```json
{
  "status": "healthy",
  "service": "Simple Ledger API"
}
```

### Get Current Balance
**GET** `/balance`

Retrieve the current account balance and transaction count.

```bash
curl -X GET http://localhost:8080/api/ledger/balance
```

**Response:**
```json
{
  "balance": 750.00,
  "transactionCount": 3
}
```

### Record a Transaction
**POST** `/transactions`

Create a new deposit or withdrawal transaction.

**Request Body:**
```json
{
  "type": "DEPOSIT|WITHDRAWAL",
  "amount": 100.50,
  "description": "Optional description"
}
```

**Examples:**

**Deposit:**
```bash
curl -X POST http://localhost:8080/api/ledger/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "type": "DEPOSIT",
    "amount": 1000.00,
    "description": "Initial deposit"
  }'
```

**Withdrawal:**
```bash
curl -X POST http://localhost:8080/api/ledger/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "type": "WITHDRAWAL",
    "amount": 250.00,
    "description": "Rent payment"
  }'
```

**Response:**
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "type": "DEPOSIT",
  "amount": 1000.00,
  "description": "Initial deposit",
  "timestamp": "2023-12-01T10:30:45.123456"
}
```

### Get Transaction History
**GET** `/transactions`

Retrieve all transactions ordered by timestamp (most recent first).

```bash
curl -X GET http://localhost:8080/api/ledger/transactions
```

**Response:**
```json
[
  {
    "id": "456e7890-e89b-12d3-a456-426614174000",
    "type": "WITHDRAWAL",
    "amount": 250.00,
    "description": "Rent payment",
    "timestamp": "2023-12-01T15:45:30.789012"
  },
  {
    "id": "123e4567-e89b-12d3-a456-426614174000",
    "type": "DEPOSIT",
    "amount": 1000.00,
    "description": "Initial deposit",
    "timestamp": "2023-12-01T10:30:45.123456"
  }
]
```

### Get Specific Transaction
**GET** `/transactions/{id}`

Retrieve a specific transaction by its ID.

```bash
curl -X GET http://localhost:8080/api/ledger/transactions/123e4567-e89b-12d3-a456-426614174000
```

**Response:**
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "type": "DEPOSIT",
  "amount": 1000.00,
  "description": "Initial deposit",
  "timestamp": "2023-12-01T10:30:45.123456"
}
```

## 🧪 Complete Usage Example

Here's a complete workflow demonstrating all features:

### 1. Check Application Health
```bash
curl -X GET http://localhost:8080/api/ledger/health
```

### 2. Check Initial Balance
```bash
curl -X GET http://localhost:8080/api/ledger/balance
# Response: {"balance":0,"transactionCount":0}
```

### 3. Make a Deposit
```bash
curl -X POST http://localhost:8080/api/ledger/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "type": "DEPOSIT",
    "amount": 1500.00,
    "description": "Salary deposit"
  }'
```

### 4. Make a Withdrawal
```bash
curl -X POST http://localhost:8080/api/ledger/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "type": "WITHDRAWAL",
    "amount": 600.00,
    "description": "Monthly expenses"
  }'
```

### 5. Check Updated Balance
```bash
curl -X GET http://localhost:8080/api/ledger/balance
# Response: {"balance":900.00,"transactionCount":2}
```

### 6. View Transaction History
```bash
curl -X GET http://localhost:8080/api/ledger/transactions
```

### 7. Test Overdraft Protection
```bash
curl -X POST http://localhost:8080/api/ledger/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "type": "WITHDRAWAL",
    "amount": 1500.00,
    "description": "Overdraft attempt"
  }'
# Response: {"error":"Insufficient funds. Current balance: 900.00"}
```

## ⚠️ Error Handling

The API provides comprehensive error handling with appropriate HTTP status codes:

### 400 Bad Request
- **Invalid amount** (negative, zero, or null):
```json
{"timestamp":"2023-12-01T10:00:00.000+00:00","status":400,"error":"Bad Request","path":"/api/ledger/transactions"}
```

- **Missing required fields**:
```json
{"timestamp":"2023-12-01T10:00:00.000+00:00","status":400,"error":"Bad Request","path":"/api/ledger/transactions"}
```

- **Insufficient funds**:
```json
{"error":"Insufficient funds. Current balance: 750.00"}
```

### 404 Not Found
- **Transaction not found**: Returns empty response with 404 status

## 🏛️ Architecture

### Package Structure
```
com.teya/
├── Main.java                 # Application entry point
├── controller/
│   └── LedgerController.java # REST endpoints
├── service/
│   └── LedgerService.java    # Business logic
├── model/
│   ├── Transaction.java      # Transaction entity
│   └── TransactionType.java  # Enum for transaction types
└── dto/
    └── TransactionRequest.java # Request DTO
```

### Key Design Decisions

1. **In-Memory Storage**: Uses `ConcurrentHashMap` for thread-safe operations
2. **Thread Safety**: `ReadWriteLock` ensures consistency for balance calculations
3. **Validation**: Bean validation with `@NotNull` and `@DecimalMin` annotations
4. **Immutable Transactions**: Transaction objects are immutable once created
5. **UUID Generation**: Automatic unique ID generation for each transaction
6. **Timestamp Tracking**: Automatic timestamp recording for transaction ordering

### Assumptions

- **Single Account**: Application manages one account
- **Positive Amounts**: Transaction amounts must be positive (type determines direction)
- **Overdraft Protection**: Withdrawals cannot exceed current balance
- **No Persistence**: Data is lost when application restarts
- **Thread Safety**: Concurrent access is supported
- **UTC Timestamps**: All timestamps use system default timezone

## 🧪 Testing

The application includes comprehensive tests:

- **Unit Tests**: Service layer, model classes, and DTOs
- **Integration Tests**: End-to-end API testing
- **Controller Tests**: REST endpoint testing with mocking

### Run All Tests
```bash
mvn test
```

### Test Coverage
- **LedgerServiceTest**: Core business logic (7 tests)
- **LedgerControllerTest**: REST API endpoints (6 tests)
- **TransactionTest**: Model validation (3 tests)
- **TransactionTypeTest**: Enum functionality (3 tests)
- **LedgerIntegrationTest**: End-to-end workflows (3 tests)

**Total: 22 tests**

## 📝 Development Notes

### Java 8 Compatibility
The code is fully compatible with Java 8, using:
- Lambda expressions instead of method references
- Anonymous classes instead of modern collection methods
- JUnit 4 instead of JUnit 5

### Spring Boot Configuration
- Uses Spring Boot 2.7.14 for Java 8 compatibility
- Embedded Tomcat server on port 8080
- JSON serialization with Jackson
- Validation with Hibernate Validator

## 🚀 Deployment

### Production Considerations
For production deployment, consider:

1. **Database Integration**: Replace in-memory storage with persistent database
2. **Authentication**: Add security layer for API access
3. **Logging**: Implement structured logging
4. **Monitoring**: Add metrics and health checks
5. **Configuration**: Externalize configuration properties
6. **Error Handling**: Enhanced error responses with correlation IDs

### Docker Deployment (Optional)
```dockerfile
FROM openjdk:8-jre-slim
COPY target/ledger-1.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 📄 License

This project is for demonstration purposes.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

---

**Need help?** Check the application health endpoint or review the test cases for usage examples. 
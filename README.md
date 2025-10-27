# Banking Transactions API

A small Spring Boot service that simulates a basic banking system using in-memory data.
It covers fundamental backend concepts — layered architecture, dependency injection, DTO-based communication, validation, error handling, and safe concurrent operations.
Everything you’d expect in a proper service design, just without a database.

---
## What It Does

- Create and retrieve bank accounts
- Transfer money between accounts (thread-safe)
- View transaction history per account
- Delete accounts (only when balance is zero)
- Input validation with proper error responses
- Swagger UI for quick testing
- Lightweight — runs entirely in memory

---
## Tech Stack

- Java 17
- Spring Boot 3.x
- Spring Web / Validation / OpenAPI
- Maven
- JUnit 5

## Project Layout
---

```
com.example.banking/
├── controller/
│   └── BankingController.java
├── dto/
│   ├── AccountResponse.java
│   ├── CreateAccountRequest.java
│   ├── ErrorResponse.java
│   ├── TransactionResponse.java
│   ├── TransferRequest.java
│   ├── TransferResponse.java
│   └── TransferDetailsResponse.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── InsufficientFundsException.java
│   └── NotFoundException.java
├── model/
│   ├── Account.java
│   └── Transaction.java
├── repository/
│   ├── AccountRepository.java
│   ├── TransactionRepository.java
│   ├── InMemoryAccountRepository.java
│   └── InMemoryTransactionRepository.java
├── service/
│   └── AccountService.java
└── BankingApplication.java
```

---

## How to Run

### Prerequisites

- Java 17 or newer
- Maven installed
- Any IDE (VS Code, IntelliJ, Eclipse)

### Steps

1. **Clone the repository:**
   ```bash
   git clone git@github.com:Saikiransiddhabathula/banking-api-takehome.git
   cd banking-api-takehome
   ```

2. **Install dependencies:**
   ```bash
   mvn clean install
   ```

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```
4. **Open Swagger:**
   Open http://localhost:8080/swagger-ui/index.html in your browser (make sure to keep the Spring Boot app running).

5. **Health Check:**
   ```bash
   http://localhost:8080/api/v1/health
   ```

## API Summary

### Accounts

| Method | Endpoint                             | Description                             |
| ------ | ------------------------------------ | --------------------------------------- |
| POST   | `/api/v1/accounts`                   | Create a new account                    |
| GET    | `/api/v1/accounts/{id}`              | Get account details                     |
| GET    | `/api/v1/accounts/{id}/transactions` | List all transactions for that account  |
| DELETE | `/api/v1/accounts/{id}`              | Delete an account (only if balance = 0) |


#### Example: Create Account – Request:
```json
{
  "name": "Alice",
  "initialBalance": 250.75
}
```

#### Response:
```json
{
  "id": 1001,
  "name": "Alice",
  "balance": 250.75
}
```
If no balance is given, it defaults to 0.

### Transfers

| Method | Endpoint            | Description                 |
| ------ | ------------------- | --------------------------- |
| POST   | `/api/v1/transfers` | Move money between accounts |

#### Example: Request:
```json
{
  "fromAccountId": 1001,
  "toAccountId": 1002,
  "amount": 97.35
}
```

#### Response (grouped):
```json
{
  "transactionId": 1,
  "amount": 97.35,
  "timestamp": "2025-10-27T03:29:28.918058Z",
  "entries": [
    { "type": "DEBIT", "accountId": 1001, "balanceAfter": 153.40 },
    { "type": "CREDIT", "accountId": 1002, "balanceAfter": 597.35 }
  ]
}
```

## Design Choices

1. Layered Architecture
Controller → Service → Repository.
Each layer does one job. No business logic in the controller.

2. Dependency Injection
The service depends on interfaces (AccountRepository, TransactionRepository), not the concrete in-memory implementations. Makes it easy to swap out for a database later.

3. Thread Safety
Each account has its own ReentrantLock.
Transfers lock both accounts in a fixed order (by ID) to avoid deadlocks.
It’s the simplest reliable approach for concurrent updates.

4. Validation
All input DTOs are annotated with @NotNull, @NotBlank, and @Min.
Validation errors are caught globally and return clear messages.

5. Error Handling
Custom exceptions for common cases:

  - NotFoundException → 404
  - InsufficientFundsException → 400
  - Everything else → 500

  Responses are consistent and human-readable.

6. Data Storage
Uses ConcurrentHashMap for accounts and CopyOnWriteArrayList for transactions.
Atomic counters generate sequential IDs.
Good enough for an in-memory simulation without persistence headaches.

### Example Error Responses

#### Account Not Found
```json
{
  "error": "Not Found",
  "details": ["account 1010 not found"]
}
```

#### Insufficient Funds
```json
{
  "error": "Insufficient Funds",
  "details": ["account 1001 has insufficient funds"]
}
```

#### Validation Failure
```json
{
  "error": "Validation Error",
  "details": ["amount: must be >= 1 cent"]
}
```


## Screenshots

### 1. Swagger UI Overview
  Shows all endpoints exposed by the API.
  <img width="1451" height="507" alt="swagger-ui" src="https://github.com/user-attachments/assets/0d61430b-24cf-4c74-9a6e-71f8b2ff0592" />

### 2. Create Account

  To test the API Use Try it out button shown in the image.

  <img width="1451" height="761" alt="Create-Account" src="https://github.com/user-attachments/assets/5c179bbf-8da1-42e9-91b4-71e59880b6ba" />


  Creates a new account with optional initial balance.
  If no balance is provided, defaults to 0.
  <img width="1451" height="625" alt="Account-Created" src="https://github.com/user-attachments/assets/fcf949d6-2c60-476a-be63-1b528ab5acfe" />

#### Response 
  <img width="1418" height="646" alt="Created-Account_Response" src="https://github.com/user-attachments/assets/7cd60d57-8cc3-4ee4-a9a6-fdf220eae173" />

### 3. Get Account Details
  Fetches a single account by ID.

#### Request
  <img width="1418" height="334" alt="Account-Fetching-By-ID" src="https://github.com/user-attachments/assets/5ae05f3e-5d70-4cbf-b487-e7344099b290" />

#### Response
  <img width="1418" height="547" alt="Account-Fetching-Response" src="https://github.com/user-attachments/assets/b7d89fe3-1947-46a3-b16a-7c93b39f2c42" />

### 4. Transfer Funds
  Transfers funds safely between two accounts.

#### Request
  <img width="1418" height="602" alt="Amount-Transfer" src="https://github.com/user-attachments/assets/e5e1e7d0-b55a-45bf-9614-300ce4d0434e" />

#### Response
  <img width="1418" height="710" alt="Transfer-Response" src="https://github.com/user-attachments/assets/689ae6f1-2620-4169-bd03-757e9bb68785" />

### 5. Get Transaction History
  Lists all transactions for a given account.

#### Request
  <img width="1418" height="342" alt="Account-Transcations-by-ID" src="https://github.com/user-attachments/assets/78da7e9f-9701-4838-b9ec-e985a7e5a34e" />

#### Response
  <img width="1418" height="678" alt="Account-Transactions-Response" src="https://github.com/user-attachments/assets/bda0acd3-3633-479d-a271-9d254635c230" />

### 6. Delete Account
  Deletes an account — only allowed if the balance is zero.
  Returns a simple success message.

#### Request
  <img width="1418" height="346" alt="Delete-Account-by-ID" src="https://github.com/user-attachments/assets/eedebfd6-b97c-44f9-9909-3bb08338fd8e" />

#### Response
  <img width="1418" height="534" alt="Delete-Account-Response" src="https://github.com/user-attachments/assets/6c543cf7-7ad6-44b6-b436-15376c422e5f" />

### 7. Error Responses
  Handles invalid inputs gracefully.

#### Insufficient Funds
  <img width="1418" height="680" alt="Insufficient-funds-Error" src="https://github.com/user-attachments/assets/18708a07-d65d-456e-a4dd-bfdf6485d06a" />

#### Account Not Found
  <img width="1418" height="324" alt="Account-notfound-error" src="https://github.com/user-attachments/assets/968fb793-98c6-44e6-b91d-e30d0ee5ad6e" />

### Testing

#### Run:
```bash
mvn test
```

Unit tests cover:

  - Happy-path transfers
  - Balance updates
  - Error cases (same account, insufficient funds, not found)
  - Validation checks
    
  Tests use the actual AccountService, not mocks, to verify logic end-to-end.

   
## Author: 

**Sai Kiran Siddhabathula** - [GitHub](https://github.com/Saikiransiddhabathula)


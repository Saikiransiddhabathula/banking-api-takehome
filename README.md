# Banking Transactions API (Spring Boot)

Simple in-memory banking API implementing:
1. Create account
2. Transfer funds
3. Get transaction history
4. Extras: health endpoint, OpenAPI docs, input validation, global error handling, thread-safe transfers

## How to run

Requires: Java 17+, Maven 3.9+

```bash
cd banking-transactions-api
mvn spring-boot:run
```

App starts on http://localhost:8080

OpenAPI UI: http://localhost:8080/swagger-ui.html

## Endpoints

### Create account
`POST /api/v1/accounts`
```json
{ "name": "Alice", "initialBalance": 100.00 }
```
**201 Created**
```json
{ "id": 1001, "name": "Alice", "balance": 100.00 }
```

### Get account
`GET /api/v1/accounts/{id}`

### Transfer
`POST /api/v1/transfers`
```json
{ "fromAccountId": 1001, "toAccountId": 1002, "amount": 25.50 }
```

### Transaction history
`GET /api/v1/accounts/{id}/transactions`

## Assumptions

- Money handled as `BigDecimal` with 2 decimal places.
- In-memory storage via concurrent collections; id sequences start at 1001.
- Transfers are atomic and thread-safe using per-account locks with a stable ordering.
- Every transfer produces two legs (DEBIT for the sender, CREDIT for the receiver) sharing the same transactionId.

## Build
```bash
mvn clean package
```
JAR at `target/banking-transactions-api-1.0.0.jar`

## Quick demo (curl)

```bash
# Create A
curl -s -X POST http://localhost:8080/api/v1/accounts   -H 'Content-Type: application/json'   -d '{"name":"Alice","initialBalance":100.00}'

# Create B
curl -s -X POST http://localhost:8080/api/v1/accounts   -H 'Content-Type: application/json'   -d '{"name":"Bob","initialBalance":50.00}'

# Transfer
curl -s -X POST http://localhost:8080/api/v1/transfers   -H 'Content-Type: application/json'   -d '{"fromAccountId":1001,"toAccountId":1002,"amount":25.50}'

# History
curl -s http://localhost:8080/api/v1/accounts/1001/transactions | jq .
```

## Notes on design

- 3-layer architecture: Controller → Service → Repository.
- DI via Spring constructors. No field injection.
- DTOs decouple HTTP payloads from internal models.
- Validation annotations + global exception handler return clear errors.
- Added `/health` and OpenAPI for nicer developer experience.

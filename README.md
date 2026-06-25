# Trading Signal Tracker

Full-stack implementation of the the backend assignment PDF. The backend is Java 17 + Spring Boot 3 with PostgreSQL persistence, Flyway migrations, Binance public price integration, validation, status evaluation, ROI calculation, Swagger/OpenAPI, scheduler support, and unit tests. The frontend is a Vite + React signal desk for creating, refreshing, tracking, and deleting signals.

## Project Structure

```text
backend/
  src/main/java/com/tradingsignaltracker/trading/
    binance/       Binance public API client
    config/        app configuration and properties
    controller/    REST endpoints
    domain/        JPA entity and enums
    dto/           request/response contracts
    exception/     global error handling
    repository/    Spring Data JPA repository
    scheduler/     scheduled status refresh
    service/       validation, evaluation, mapping, orchestration
  src/main/resources/db/migration/ Flyway SQL schema
  src/test/java/ focused JUnit 5 + Mockito tests
frontend/
  src/ React UI, typed API client, styles
docker-compose.yml PostgreSQL for local development
BUILD_LOG.md resumable completion/error log
```

## Requirements

- Java 17+
- Docker Desktop, for local PostgreSQL
- Node.js 20+
- Maven is not required globally. Use `backend/mvnw.cmd` on Windows or `backend/mvnw` on macOS/Linux.

## Database Setup

Start PostgreSQL:

```bash
docker compose up -d postgres
```

Default connection:

```text
Database: trading_signal_tracker
User: trading_signal_tracker
Password: trading_signal_tracker
JDBC URL: jdbc:postgresql://localhost:5432/trading_signal_tracker
```

Flyway creates the `trading_signals` table automatically when the backend starts.

## Run Backend

Windows:

```bash
cd backend
mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
cd backend
chmod +x mvnw
./mvnw spring-boot:run
```

Backend URL: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui.html`

OpenAPI JSON: `http://localhost:8080/v3/api-docs`

For a quick local demo without PostgreSQL, use the H2-backed dev profile:

```bash
cd backend
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

Dev profile H2 console: `http://localhost:8080/h2-console`

Configuration can be overridden with environment variables:

```text
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
BINANCE_BASE_URL
APP_CORS_ALLOWED_ORIGINS
SIGNAL_EVALUATION_DELAY_MS
```

## Run Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:5173`

To point the frontend at a different backend:

```bash
VITE_API_BASE_URL=http://localhost:8080 npm run dev
```

On Windows PowerShell:

```powershell
$env:VITE_API_BASE_URL="http://localhost:8080"; npm run dev
```

## API Endpoints

```http
POST   /api/signals
GET    /api/signals
GET    /api/signals/{id}
GET    /api/signals/{id}/status
DELETE /api/signals/{id}
```

Example create request:

```json
{
  "symbol": "BTCUSDT",
  "direction": "BUY",
  "entryPrice": 65000,
  "stopLoss": 63000,
  "targetPrice": 69000,
  "entryTime": "2026-06-23T08:00:00Z",
  "expiryTime": "2026-06-24T08:00:00Z"
}
```

## Business Logic

- BUY signal: `stopLoss < entryPrice` and `targetPrice > entryPrice`.
- SELL signal: `stopLoss > entryPrice` and `targetPrice < entryPrice`.
- Expiry must be after entry time.
- Entry time may be up to 24 hours in the past.
- Status starts as `OPEN`.
- BUY target: current price `>= targetPrice`.
- BUY stop loss: current price `<= stopLoss`.
- SELL target: current price `<= targetPrice`.
- SELL stop loss: current price `>= stopLoss`.
- `TARGET_HIT`, `STOPLOSS_HIT`, and `EXPIRED` are final states.
- ROI is returned at two decimal precision:
  - BUY: `(currentPrice - entryPrice) / entryPrice * 100`
  - SELL: `(entryPrice - currentPrice) / entryPrice * 100`

Open signals are evaluated on read and by a scheduled background task.

## Verification

Backend:

```bash
cd backend
mvnw.cmd test
mvnw.cmd package
```

Frontend:

```bash
cd frontend
npm run lint
npm run build
```

Verified locally on June 25, 2026:

- Backend package: success
- Backend tests: 10 passed, 0 failures
- Frontend lint: success
- Frontend production build: success

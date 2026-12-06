# Real-Time Fraud & Risk Scoring Microservice

[![CI](https://github.com/illiatkachenko0804/fraude-scoring/actions/workflows/ci.yml/badge.svg)](https://github.com/illiatkachenko0804/fraude-scoring/actions/workflows/ci.yml)

This project implements a real-time financial transaction risk-scoring microservice built with **Java 21** and **Spring Boot**. It evaluates incoming payment transactions against pluggable fraud rules, returns an instant decision (`APPROVE`, `CHALLENGE`, or `BLOCK`) with a `0–100` risk score and triggered reasons, and persists an audit trail in PostgreSQL.

## Tech Stack
- **Language & Framework:** Java 21, Spring Boot 4.2, Gradle
- **Rules Engine:** Strategy pattern (`List<RiskRule>` auto-wired by Spring)
- **Datastores:** PostgreSQL + jOOQ (type-safe SQL, Flyway migrations), Redis (`ZSET` sliding-window velocity checks)
- **Testing (TDD):** Spock Framework (data-driven `where:` specs, `Mock()`), Testcontainers (PostgreSQL & Redis)
- **Infrastructure & CI:** Multi-stage Docker (JRE 21), Docker Compose, Kubernetes (`Deployment`, `Service`, `ConfigMap`, `Secret`, `HPA`, liveness/readiness probes), GitHub Actions CI

## Risk Rules & Scoring Engine

Every rule returns points and an optional reason code. Scores are summed and clamped to `0–100`:
- `0–39`: **`APPROVE`**
- `40–69`: **`CHALLENGE`**
- `70–100`: **`BLOCK`**

| Rule | Datastore | Condition | Score | Reason Code |
| :--- | :--- | :--- | :---: | :--- |
| **Geo Mismatch** | Stateless | `cardCountry != ipCountry` (case-insensitive) | `+30` | `GEO_MISMATCH` |
| **Merchant Blacklist** | PostgreSQL (jOOQ) | `merchantId` present in `blacklisted_merchants` | `+80` | `BLACKLISTED_MERCHANT` |
| **Velocity Check** | Redis (`ZSET`) | `> 5` tx in 60s / `> 20` tx in 1h | `+45` / `+30` | `HIGH_VELOCITY_1M` / `HIGH_VELOCITY_1H` |
| **Amount Anomaly** | PostgreSQL (jOOQ) | `>= 3x` / `>= 10x` user's same-currency avg (or `> 5000` for new user) | `+25` / `+50` | `HIGH_AMOUNT_ANOMALY` / `EXTREME_AMOUNT_ANOMALY` |

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/transactions/evaluate` | Evaluate a transaction and return verdict, `riskScore` (`0–100`), and `reasons` |
| `GET` | `/api/v1/users/{userId}/risk-history` | Retrieve a user's saved risk evaluations (newest first) |
| `GET` | `/health` | Service health (`liveness` and `readiness` probes for Kubernetes) |

### Example Request & Response
```bash
curl -X POST http://localhost:8080/api/v1/transactions/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-123",
    "amount": 100.00,
    "currency": "PLN",
    "merchantCountry": "PL",
    "ipCountry": "PL",
    "cardCountry": "DE",
    "merchantId": "merchant-123",
    "timestamp": "2026-12-06T12:00:00Z"
  }'
```
*(Sample response when both `GeoMismatchRule` and `BlacklistRule` trigger — capped at `100`:)*
```json
{
  "verdict": "BLOCK",
  "riskScore": 100,
  "reasons": ["GEO_MISMATCH", "BLACKLISTED_MERCHANT"]
}
```

## Running the Project

### Prerequisites
- Java 21
- Docker & Docker Compose

### Option 1: Docker Compose (Recommended — App + PostgreSQL + Redis)
```bash
cp .env.example .env
docker compose up --build
```

### Option 2: Run Locally with Gradle
Start PostgreSQL and Redis, then run the app:
```bash
docker compose up -d postgres redis
./gradlew bootRun
```

Check health:
```bash
curl -i http://localhost:8080/health
```

### Run Tests (Spock Unit + Testcontainers Integration)
```bash
./gradlew test
```

### Option 3: Kubernetes (`kind` / Minikube / GKE)
1. Build and load the image (for local `kind` cluster):
   ```bash
   docker build -t fraud-scoring:local .
   kind load docker-image fraud-scoring:local --name fraud-scoring
   ```
2. Create your secret from the template (never commit `k8s/secret.yaml`):
   ```bash
   cp k8s/secret.yaml.example k8s/secret.yaml
   ```
3. Apply manifests (`Deployment`, `Service`, `ConfigMap`, `Secret`, `HPA`):
   ```bash
   kubectl apply -f k8s/
   ```

## License
This project is licensed under the [MIT License](LICENSE).
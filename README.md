# Real-Time Fraud & Risk Scoring Microservice

This projects illustrates implementation of a real-time financial transaction risk-scoring microservice built with **Java 21** and **Spring Boot**. It evaluates incoming card/payment transactions against pluggable fraud rules, returns an instant decision (`APPROVE`, `CHALLENGE`, or `BLOCK`) with a `0–100` risk score and triggered reasons, and records an audit trail.

## Tech Stack
- **Language & Framework:** Java 21, Spring Boot 4.2, Gradle
- **Rules Engine:** Strategy / Chain of Responsibility pattern
- **Datastores:** PostgreSQL + jOOQ (type-safe SQL, Flyway migrations), Redis (sliding-window velocity checks)
- **Testing (TDD):** Spock Framework (data-driven `where:` specs, `Mock()`), Testcontainers (PostgreSQL & Redis)
- **Infrastructure:** Multi-stage Docker (JRE 21), Docker Compose, Kubernetes (`Deployment`, `Service`, `ConfigMap`, `Secret`, `HPA`, liveness/readiness probes), GitHub Actions CI

## Risk Rules (Architecture)
1. **Velocity Check (Redis):** Counts user transactions over sliding 60-second and 1-hour windows using Redis `ZSET`.
2. **Geo Mismatch & Blacklist (PostgreSQL + jOOQ):** Detects card/merchant vs. IP country mismatches and blocks sanctioned or high-risk merchants.
3. **Amount Anomaly:** Flags transactions deviating significantly from the user's historical average spend.

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/transactions/evaluate` | Evaluate a transaction and return verdict, risk score (`0–100`), and reasons |
| `GET` | `/api/v1/users/{id}/risk-history` | Retrieve a user's historical risk evaluations |
| `GET` | `/health` | Service health (`liveness` and `readiness` probes for Kubernetes) |

## Getting Started (Local)

### Prerequisites
- Java 21
- Docker (for PostgreSQL, Redis, and Testcontainers)

### Run the application
```bash
./gradlew bootRun
```

Check health:
```bash
curl -i http://localhost:8080/health
```

### Run tests
```bash
./gradlew test
```

## License
This project is licensed under the [MIT License](LICENSE).
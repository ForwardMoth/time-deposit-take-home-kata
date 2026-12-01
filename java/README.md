# Time Deposit

Java 17 multi-module Maven project for a time-deposit REST API and a Java integration client. The root POM builds the `src`, `api`, and `client` modules in dependency order.

## Project structure

```text
java/
├── pom.xml                 # Maven reactor and shared version management
├── Dockerfile              # Layered image build for the server
├── .dockerignore           # Excludes local build output from the image context
├── api/                    # Shared request/response contract library
│   └── src/main/java/      # DTOs consumed by controllers and REST clients
├── src/                    # Spring Boot application and business logic
│   ├── src/main/java/      # Domain, controllers, use cases, persistence, config
│   ├── src/main/resources/ # Application config and Flyway migrations
│   └── src/test/java/      # Unit and HTTP integration tests
└── client/                 # Standalone Java REST integration library
    └── src/main/java/      # RestClient wrapper using shared API contract DTOs
```

Both `src` and `client` depend on `time-deposit-api`. That module owns request and response DTOs; controllers use these types for their contracts, and the REST client uses the same types in its public methods. `InterestPolicy` defines the calculation contract, and each plan has its own Spring component. To introduce a plan, add its identifier to `PlanType` and implement `InterestPolicy` with that plan's calculation; Spring injects the available policies into `TimeDepositCalculator`.

## Run locally

From this directory:

```bash
docker compose up --build
```

The API listens at `http://localhost:8080`. Swagger UI is at [`/swagger-ui.html`](http://localhost:8080/swagger-ui.html), and the OpenAPI JSON is at [`/v3/api-docs`](http://localhost:8080/v3/api-docs). The management port is `8081`; Compose checks its readiness endpoint. If PostgreSQL port `5432` is already in use, set `POSTGRES_HOST_PORT=5433` before starting Compose.

## API

| Method | Path | Contract |
| --- | --- | --- |
| `GET` | `/api/time-deposits?page=0&size=20` | Page of deposits with withdrawal history |
| `POST` | `/api/time-deposits/update-balances` | Apply monthly interest; request has no body |

GET defaults to page `0`, size `20`, with a maximum size of `100`. Results are sorted by ID. The POST accrues once per deposit per UTC month. The ledger makes repeats in the same month safe.

The default rate limit is 60 requests per minute per remote IP. Rate-limited calls return `429` and a `Retry-After` header. Configure `API_RATE_LIMIT_REQUESTS`, `API_RATE_LIMIT_WINDOW` (ISO-8601 duration, default `PT1M`) and `API_RATE_LIMIT_ENABLED`. Limits are held in memory per instance; use a gateway or distributed store for a multi-instance deployment.

## Production monitoring and deployment

The application writes one JSON log event per line to standard output. Forward container output to the platform log collector; keep credentials and sensitive customer data out of log fields. The application uses UTC timestamps and includes its application name in each event.

Spring Boot Actuator exposes health/readiness/liveness, metrics, and Prometheus scrape endpoints on the separate management port (default `8081`): `/actuator/health/readiness`, `/actuator/health/liveness`, `/actuator/metrics`, and `/actuator/prometheus`. Keep this port on a private monitoring network; Prometheus should scrape each running instance.

For multiple instances, use a load balancer or orchestrator with health checks and point every instance at the same PostgreSQL database. The monthly update is protected by PostgreSQL row locks and a unique accrual ledger. The Caffeine query cache and IP rate limiter are currently local to each process: use a shared cache with cross-instance invalidation (or disable query caching), and enforce a global rate limit at an API gateway or with a distributed limiter. Size each instance's connection pool so the sum stays within PostgreSQL's connection budget. In production, supply database credentials through a secret manager and run schema migrations as a controlled deployment step.

## Java client

The `client` module builds a reusable `TimeDepositRestClient` that returns the shared `PageResponse<TimeDepositView>` contract types.

```bash
mvn -pl client -am install
```

Consumer dependency coordinates and usage are in [`client/README.md`](client/README.md).

## Tests and coverage

```bash
mvn verify
```

The `src` module uses parameterized tests for plan eligibility boundaries and rate calculations, plus Testcontainers integration tests for HTTP endpoints. Add boundary cases for a new policy to the parameterized test data sources. JaCoCo enforces 75% line coverage and writes its report to `src/target/site/jacoco/index.html`.

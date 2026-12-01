# Time Deposit

Java 17 multi-module Maven project for a time-deposit REST API and a Java integration client. The root POM builds the `src`, `api`, and `client` modules in dependency order.

## Project structure

```text
java/
├── pom.xml                 # Maven reactor and shared version management
├── Dockerfile              # Layered image build for the server
├── .dockerignore           # Excludes local build output and .env files
├── .env.example            # Local Compose settings template (no real secrets)
├── api/                    # Shared request/response contract library
│   └── src/main/java/      # DTOs consumed by controllers and REST clients
├── src/                    # Spring Boot application and business logic
│   ├── src/main/java/      # Domain, controllers, use cases, persistence, config
│   ├── src/main/resources/ # Application config and Flyway migrations
│   └── src/test/java/      # Unit and HTTP integration tests
└── client/                 # Standalone Java REST integration library
    ├── src/main/java/      # RestClient wrapper using shared API contract DTOs
    └── src/test/java/      # HTTP contract tests using a mock server
```

Both `src` and `client` depend on `time-deposit-api`. That module owns request and response DTOs; controllers use these types for their contracts, and the REST client uses the same types in its public methods. `InterestPolicy` defines the calculation contract, and each plan has its own Spring component. To introduce a plan, add its identifier to `PlanType` and implement `InterestPolicy` with that plan's calculation; Spring injects the available policies into `TimeDepositCalculator`.

The plan percentages are interpreted as nominal annual rates and divided by 12 for a monthly accrual. Each accrual is rounded to two decimal places using `HALF_UP`. The eligibility boundaries are inclusive: basic and student deposits start earning after day 30, student deposits stop earning after day 365, and premium deposits start earning after day 45.

## Run locally

From this directory:

```bash
cp .env.example .env
# Edit .env and replace POSTGRES_PASSWORD with a local-only password.
docker compose up --build
```

The API listens at `http://localhost:8080`. Swagger UI is at [`/swagger-ui.html`](http://localhost:8080/swagger-ui.html), and the OpenAPI JSON is at [`/v3/api-docs`](http://localhost:8080/v3/api-docs). The management port is `8081`; Compose checks its readiness endpoint. If PostgreSQL port `5432` is already in use, change `POSTGRES_HOST_PORT` in `.env` to `5433`.

`.env` is ignored by Git and is for local Compose runs only. `.env.example` lists the supported variables and contains a placeholder password; copy it to `.env` and set your own local value. Do not commit `.env`, put real secrets in `.env.example`, or bake secrets into the Docker image. For deployed environments, inject database credentials from the platform's secret manager. When running the application outside Compose, provide `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` through the process environment.

## API

| Method | Path | Contract |
| --- | --- | --- |
| `GET` | `/api/time-deposits?page=0&size=20` | Page of deposits with withdrawal history |
| `POST` | `/api/time-deposits/update-balances` | Apply monthly interest; request has no body |

GET defaults to page `0`, size `20`, with a maximum size of `100`. Results are sorted by ID. The POST accrues once per deposit per UTC month. The ledger makes repeats in the same month safe.

The default rate limit is 60 requests per minute per remote IP. Rate-limited calls return `429` and a `Retry-After` header. Configure `API_RATE_LIMIT_REQUESTS`, `API_RATE_LIMIT_WINDOW` (ISO-8601 duration, default `PT1M`) and `API_RATE_LIMIT_ENABLED` in `.env` for Compose runs. Limits are held in memory per instance; use a gateway or distributed store for a multi-instance deployment.

## Production monitoring and deployment

The application writes one JSON log event per line to standard output. Forward container output to the platform log collector; keep credentials and sensitive customer data out of log fields. The application uses UTC timestamps and includes its application name in each event.

Spring Boot Actuator exposes health/readiness/liveness, metrics, and Prometheus scrape endpoints on the separate management port (default `8081`): `/actuator/health/readiness`, `/actuator/health/liveness`, `/actuator/metrics`, and `/actuator/prometheus`. Keep this port on a private monitoring network; Prometheus should scrape each running instance.

Authentication and authorization are not implemented because the take-home contract does not require them. Before production use, protect the balance-update operation and deposit data with the service's identity and access-control model, terminate TLS at a trusted edge, and keep the management port private.

### Horizontal scaling (design notes)

Horizontal scaling is a deployment option, not part of this take-home implementation. The API can run as multiple stateless replicas behind a load balancer, with every replica using the same PostgreSQL database. Health/readiness endpoints are available for an orchestrator, and monthly accruals use database row locks plus a unique accrual ledger to prevent duplicate processing across replicas.

Before increasing the replica count in production, address these shared-state and capacity concerns:

- The Caffeine query cache is local to each process. Use a shared cache with invalidation, or disable this cache when replicas can return stale or inconsistent pages.
- The IP rate limiter is local to each process, so the effective limit grows with replica count. Enforce a global limit at an API gateway or use a distributed limiter.
- The limiter keys on the servlet remote address. Behind a reverse proxy, configure client-address forwarding only for trusted proxies or enforce the limit at the gateway; do not trust arbitrary `X-Forwarded-For` values.
- Set each replica's connection pool so the combined connections fit the PostgreSQL budget; monitor database load and tune replica count accordingly.
- Inject credentials from a secret manager, and run schema migrations as a controlled deployment step so multiple replicas do not race to migrate.
- Configure the orchestrator's readiness/liveness probes against the existing Actuator endpoints and scrape metrics from each replica.

Kubernetes manifests and Helm charts are intentionally not included: they would add deployment machinery without improving the core exercise. They become useful when the service needs repeatable releases across multiple environments or is deployed alongside other services.

## AI-assisted development

The developer first plans and discusses the task, then decomposes it into prioritized tasks with acceptance criteria. Tasks are run in bounded steps; the developer manually reviews the code and tests, adds personal corrections, and iteratively improves the solution. [`AI_WORKFLOW.md`](AI_WORKFLOW.md) documents the tools and reusable prompts for planning, task execution, and review. AI output remains a draft until the developer accepts it.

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

The `src` module uses parameterized tests for plan eligibility boundaries and rate calculations, plus Testcontainers integration tests for HTTP endpoints. The `client` module verifies its GET and POST HTTP contracts with a mock server. Add boundary cases for a new policy to the parameterized test data sources. JaCoCo enforces 75% line coverage for the server module and writes its report to `src/target/site/jacoco/index.html`.

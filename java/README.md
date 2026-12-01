# Time Deposit

Java 17 multi-module Maven project for a time-deposit REST API and a Java integration client. The root POM builds the `src`, `api`, and `client` modules in dependency order.

## Project structure

```text
java/
├── pom.xml                 # Maven reactor and shared version management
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
docker compose up -d postgres
mvn -pl src -am install -DskipTests
java -jar src/target/time-deposit-server-1.0-SNAPSHOT.jar
```

The API listens at `http://localhost:8080`. Swagger UI is at [`/swagger-ui.html`](http://localhost:8080/swagger-ui.html), and the OpenAPI JSON is at [`/v3/api-docs`](http://localhost:8080/v3/api-docs).

## API

| Method | Path | Contract |
| --- | --- | --- |
| `GET` | `/api/time-deposits?page=0&size=20` | Page of deposits with withdrawal history |
| `POST` | `/api/time-deposits/update-balances` | Apply monthly interest; request has no body |

GET defaults to page `0`, size `20`, with a maximum size of `100`. Results are sorted by ID. The POST accrues once per deposit per UTC month. The ledger makes repeats in the same month safe.

The default rate limit is 60 requests per minute per remote IP. Rate-limited calls return `429` and a `Retry-After` header. Configure `API_RATE_LIMIT_REQUESTS`, `API_RATE_LIMIT_WINDOW` (ISO-8601 duration, default `PT1M`) and `API_RATE_LIMIT_ENABLED`. Limits are held in memory per instance; use a gateway or distributed store for a multi-instance deployment.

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

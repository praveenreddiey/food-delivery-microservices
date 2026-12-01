# restaurant-service

Restaurants and their menus. API: [openapi.yaml](../../contracts/restaurant-service/openapi.yaml).
Spec: [001-restaurant-catalog](../../specs/001-restaurant-catalog/spec.md).

## Run locally (PowerShell, from the repository root)

1. Copy `infra/.env.example` to `infra/.env` and set `RESTAURANT_DB_PASSWORD`.
2. Start the database: `docker compose -f infra/docker-compose.yml up -d --wait`
3. Give the service the same password: `$env:RESTAURANT_DB_PASSWORD = '<the password>'`
4. Run it: `cd services/restaurant-service; .\mvnw.cmd spring-boot:run`

It listens on http://localhost:8082. There is **no authentication yet**, so run it locally only.

## Test

`.\mvnw.cmd verify` runs unit tests and integration tests. Docker must be running,
because the tests start their own PostgreSQL.

## Where things are

| Path | Contents |
|---|---|
| `catalog/` | Controller, business rules, entities, repositories |
| `common/error/` | Exceptions and the one error handler |
| `common/logging/` | Trace ID filter (`X-Trace-Id`) |


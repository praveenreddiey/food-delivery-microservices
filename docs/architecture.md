# Architecture

A food-ordering backend split into microservices. It is a **learning project**:
each piece exists to teach a specific microservices concept (see [roadmap.md](roadmap.md)).

## System overview

```
                         ┌──────────────────────────┐
  Client (curl/Postman)  │       API Gateway        │  routing, JWT check, rate limiting,
  ─────────────────────▶ │  (Spring Cloud Gateway)  │  load balancing, request/trace IDs
                         └────────────┬─────────────┘
          ┌──────────────┬────────────┼──────────────┬───────────────┐
          ▼              ▼            ▼              ▼               ▼
   ┌────────────┐ ┌────────────┐ ┌──────────┐ ┌────────────┐ ┌────────────┐
   │   auth     │ │ restaurant │ │  order   │ │  payment   │ │  delivery  │
   │  service   │ │  service   │ │ service  │ │  service   │ │  service   │
   └─────┬──────┘ └─────┬──────┘ └────┬─────┘ └─────┬──────┘ └─────┬──────┘
         ▼              ▼             ▼             ▼              ▼
      auth-db     restaurant-db   order-db     payment-db     delivery-db
                        ▲
                      Redis (menu cache)

   order ──HTTP──▶ restaurant, payment       (synchronous: "is it in stock?", "charge")
   order ──events──▶ broker ──▶ delivery     (asynchronous: "OrderPaid" → assign rider)
```

## Services

| Service | Port | Owns (its own database) | Main responsibility |
|---|---|---|---|
| `api-gateway` | 8080 | nothing | Single entry point: routing, auth check, rate limit, load balancing |
| `auth-service` | 8081 | users, credentials | Register/login, issue JWTs |
| `restaurant-service` | 8082 | restaurants, menu items, stock | Browse restaurants and menus, reserve/release stock |
| `order-service` | 8083 | orders, order status history | Place orders, run the order saga |
| `payment-service` | 8084 | wallets, payments, refunds | Charge and refund (fake money), idempotent |
| `delivery-service` | 8085 | riders, assignments | Assign riders when an order is paid |

Ports are the local-development defaults and are set in each service's
`application.yml`, overridable with the `SERVER_PORT` env var.

## Rules that hold across all services

1. **Database per service.** A service never reads another service's tables.
   It asks that service through its API or reacts to its events.
2. **Contracts are the boundary.** Each service's public API is defined in
   `contracts/<service>/openapi.yaml` *before* it is implemented
   (see [spec-driven-workflow.md](spec-driven-workflow.md)).
3. **Stateless services.** No in-memory session state, so any number of copies
   can run behind the load balancer.
4. **Every request carries a trace ID** from the gateway through every hop and
   into every log line.
5. **No shared business-logic library.** Services may share *contracts* (generated
   clients), not internal code. Duplication of small helpers is accepted to keep
   services independently deployable.

## Repository layout

```
food-delivery-microservices/
├── AGENTS.md                 # rules for AI agents (and humans) working here
├── README.md
├── docs/                     # architecture, conventions, workflow, error handling
├── specs/                    # one folder per feature: spec.md, plan.md, tasks.md
│   └── _templates/
├── contracts/                # OpenAPI (REST) and AsyncAPI (events) per service
│   └── <service>/openapi.yaml
├── services/                 # one independent Spring Boot project per service
│   └── <service>/
├── infra/                    # docker-compose, k8s manifests, observability config
├── .github/workflows/        # CI: builds and tests every pull request
└── pom.xml                   # aggregator only: builds all services in one command
```

The root `pom.xml` is an **aggregator**, not a parent. Each service inherits
directly from `spring-boot-starter-parent`, so it can be built and deployed alone.

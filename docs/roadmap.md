# Roadmap

Each phase is a working system on its own and is built as one or more features
following [spec-driven-workflow.md](spec-driven-workflow.md).
Phases 1–5 cover the core ideas; 6–8 make it production-like.

| Phase | Goal | Concepts learned | Status |
|---|---|---|---|
| 0 | Repo, conventions, workflow | Spec-driven development, contract-first APIs | Done |
| 1 | `restaurant-service` alone | REST design, status codes, validation, RFC 9457 errors, OpenAPI contract, Flyway, Testcontainers | Built, not yet merged |
| 2 | `api-gateway` + `auth-service` | Gateway routing, JWT auth at the edge, rate limiting (`429`), request/trace IDs | Not started |
| 3 | Scale `restaurant-service` | Load balancing (round-robin, least-connections), stateless services, service discovery, Redis caching, health checks, graceful shutdown | Not started |
| 4 | `order-service` → restaurant/payment | Service-to-service calls, generated clients, timeouts, retries with backoff, circuit breaker, bulkhead | Not started |
| 5 | Distributed order transaction | Saga (orchestration), compensating actions, idempotency keys, eventual consistency | Not started |
| 6 | Events + `delivery-service` | Message broker, transactional outbox, choreography, dead-letter queues, AsyncAPI contracts | Not started |
| 7 | Observability | Structured logs, distributed tracing (OpenTelemetry + Jaeger), metrics (Prometheus + Grafana) | Not started |
| 8 | Kubernetes + CI/CD | Deployments, k8s Services/DNS, autoscaling, rolling deploys, GitHub Actions, contract testing | Not started |

Update the **Status** column when a phase's features are merged.

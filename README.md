# Food Delivery Microservices

A food-ordering backend (think a mini food-delivery app for Hyderabad) built with
Spring Boot to learn microservices hands-on: API gateway, REST design, load
balancing, service discovery, distributed transactions (sagas), idempotency,
events, resilience, observability and Kubernetes.

Development is **spec-driven**: every feature starts as a written spec and an
OpenAPI contract, and code is written to match them and tested.

## Where to start

1. [docs/architecture.md](docs/architecture.md): the services and how they talk
2. [docs/roadmap.md](docs/roadmap.md): the phases and what each one teaches
3. [docs/spec-driven-workflow.md](docs/spec-driven-workflow.md): how a feature goes from idea to code
4. [docs/conventions.md](docs/conventions.md) and [docs/error-handling.md](docs/error-handling.md): the rules code follows
5. [docs/decisions/](docs/decisions/README.md): why each choice was made, with alternatives, trade-offs and interview questions
6. [AGENTS.md](AGENTS.md): rules for AI agents (and humans) changing this repo

## Prerequisites

- Java 21
- Docker (for PostgreSQL and Testcontainers)
- Maven is optional: each service ships the Maven Wrapper

## Status

Phase 1: [restaurant-service](services/restaurant-service/README.md) is built. See the roadmap.

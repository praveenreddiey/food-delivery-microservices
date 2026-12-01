# 0002: One database per service

- **Status:** Accepted
- **Date:** 2026-11-29
- **Roadmap phase:** 0 (applies from phase 1)

## Context

Order, Payment, Restaurant and Delivery all deal with "an order". The tempting
shortcut is one shared database where Order simply joins the payments table.

## The concept in plain words

Each service owns its data. No other service may read or write its tables; they
must go through its API or listen to its events. This is what makes services
*independently deployable*: you can change Payment's schema without coordinating
with anyone.

## Options considered

| Option | Gains | Costs | Better choice when... |
|---|---|---|---|
| **Database per service** | Real independence; each service can scale and change schema alone; failures are contained | No cross-service joins or ACID transactions; need sagas, events, data duplication | You actually want microservices (our case) |
| Shared database, separate schemas per service | Cheaper to run; still some separation | Easy to "just join across schemas", which recouples services | Small team, early migration from a monolith |
| One shared database | Simple joins and transactions | A "distributed monolith": services are split but can't change independently | A modular monolith, honestly named |

We run one PostgreSQL *container* locally with a separate database per service,
to save laptop memory. The rule is about ownership and access, not container count.

## Decision

Database per service. Losing cross-service transactions is not a downside for us:
it is what forces us to learn sagas, idempotency and eventual consistency.

## Consequences

- Easier: each service evolves and scales alone.
- Harder: "place order" spans 3 databases, so it needs a saga (phase 5).
  Reports across services need an aggregated read model (CQRS, optional).

## Interview angle

**Q:** Why not share one database between microservices?
**A:** Because the schema becomes a hidden contract: any change can break other
services, so you lose independent deployment, which is the main reason to have
microservices. You'd have a distributed monolith with network overhead and no benefit.

**Q:** Then how do you do a transaction across services?
**A:** You don't use a distributed ACID transaction (2PC doesn't scale well and
couples availability). You use a saga: a sequence of local transactions, each with a
compensating action that undoes it if a later step fails.

**Q:** How do you query data that lives in several services?
**A:** API composition (call each service and combine results) for simple cases, or
CQRS: maintain a read-optimized copy built from events for complex queries.

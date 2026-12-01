# 0003: HTTP for queries and commands that need an answer, events for facts

- **Status:** Accepted
- **Date:** 2026-11-29
- **Roadmap phase:** 4–6

## Context

Services must talk to each other. Some interactions need an answer before the
caller can continue ("is this item in stock?"); others just announce that
something happened ("the order was paid").

## The concept in plain words

- **Synchronous:** the caller sends a request and *waits* for the response (REST over HTTP).
  Simple, but the caller is only as available as the service it calls.
- **Asynchronous:** the caller publishes a message to a **broker** and moves on;
  interested services consume it whenever they can. The services are decoupled
  in time: Delivery can be down for a minute and catch up afterwards.

## Options considered

| Option | Gains | Costs | Better choice when... |
|---|---|---|---|
| **Mix: sync for needs-an-answer, async for facts** | Each interaction uses the style that fits it | Two mechanisms to learn and operate | Most real systems (our case) |
| Everything synchronous (REST) | Simplest to build and debug; immediate errors | Chains of calls: one slow service slows all; availability multiplies down (99.9% × 99.9% × 99.9% ≈ 99.7%) | Few services, short call chains |
| Everything asynchronous (events only) | Maximum decoupling and resilience | Hard to answer the user immediately; harder to debug; eventual consistency everywhere | Pipelines and back-office processing |
| gRPC instead of REST for sync calls | Faster, binary, strongly typed | Harder to debug with curl; less browser-friendly | High-volume internal calls (an optional experiment in phase 4) |

## Decision

Synchronous REST where the caller needs the answer to continue (client calls,
stock check, payment charge). Asynchronous events for facts that others react to
(`OrderPaid`, `OrderCancelled`). Phases 1–5 use only REST; events arrive in phase 6.

## Consequences

- Easier: the user gets an immediate answer when placing an order.
- Harder: sync calls need timeouts, retries and circuit breakers (phase 4);
  async consumers must handle duplicates and out-of-order messages (phase 6).

## Interview angle

**Q:** When would you choose synchronous over asynchronous communication?
**A:** Synchronous when the caller needs the result to proceed and the user is
waiting, like checking stock. Asynchronous when you're announcing a fact and
others react independently, like notifying delivery that an order was paid. It
decouples availability and absorbs load spikes.

**Q:** What's the risk of long synchronous call chains?
**A:** Latency adds up and availability multiplies down, and one slow service can
exhaust threads upstream (cascading failure). Mitigate with timeouts, circuit
breakers and bulkheads, or by making parts of the chain asynchronous.

**Q:** What problems does async messaging introduce?
**A:** At-least-once delivery means duplicates, so consumers must be idempotent.
Ordering isn't guaranteed globally. And publishing an event in the same step as a
DB write can lose one of them: the transactional outbox pattern solves that.

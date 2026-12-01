# 0005: Hand-written controllers, contract kept as the design

- **Status:** Accepted (supersedes the code-generation part of [0001](0001-spec-driven-contract-first.md))
- **Date:** 2026-11-30
- **Roadmap phase:** 1

## Context

The first service generated its controller interface and DTOs from OpenAPI. The
paths and HTTP methods were then invisible in our own code, which got in the way
of learning Spring, and there is no consumer of the API yet.

## The concept in plain words

With **generation**, the YAML produces the Java. With **hand-written** controllers
we write `@GetMapping` and request/response records ourselves. Specs and the
contract are still written first.

## Options considered

| Option | Gains | Costs | Better choice when... |
|---|---|---|---|
| **Hand-written, YAML written first** | Everything visible in one place; practises what interviews ask | Nothing enforces that YAML and code match | Learning, or few consumers (our case) |
| Generated from the contract | Compiler catches drift; DTOs come free | Indirection and build setup | Several teams consume the API |
| Code-first with springdoc | Docs always match the code; one source | Contract is no longer designed up front; a new dependency | One consumer, fast iteration |

## Decision

Hand-written controllers. Keep `openapi.yaml` as the design agreed before coding,
and keep specs and acceptance criteria unchanged.

## Consequences

- Easier: reading and debugging the request flow.
- Harder: **the YAML can drift from the code.** Update both in one commit. Add
  contract tests by phase 8, and revisit generating *clients* in phase 4.

## Interview angle

**Q:** How do you keep API documentation in step with the code?
**A:** Either generate one from the other, or test the running service against the
contract in CI. Relying on discipline alone, as we do for now, eventually drifts.

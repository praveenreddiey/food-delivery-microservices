# 0001: Spec-driven, contract-first development

- **Status:** Superseded by [0005](0005-hand-written-controllers.md) (code generation only)
- **Date:** 2026-11-29
- **Roadmap phase:** 0

## Context

Six services will call each other. If each team (here: each service) designs its
API while coding, callers find out about changes when something breaks at runtime.
We also want every feature to have clear, testable goals before code exists.

## The concept in plain words

- **Spec-driven development:** write down *what* and *why* (with acceptance
  criteria) first, agree on it, then build. The spec is the source of truth.
- **Contract-first (API-first):** write the API description (OpenAPI YAML) first,
  then generate code from it. The opposite is **code-first**: write controllers
  and generate the OpenAPI docs from annotations (e.g. springdoc).

## Options considered

| Option | Gains | Costs | Better choice when... |
|---|---|---|---|
| **Contract-first + written specs** | API agreed before code; consumers can build in parallel from the same file; generated clients can't drift; specs become test cases | More files and upfront thinking; generator config to learn; generated code can feel rigid | Several services or teams depend on each other's APIs (our case) |
| Code-first (springdoc generates OpenAPI) | Fastest to start; one place to change; docs always match code | API shape is an accident of the code; breaking changes are easy to ship unnoticed | A single service with one consumer, or a prototype |
| No formal contract (just code + README) | Zero overhead | Integration bugs found late; no client generation | Throwaway experiments |

## Decision

Contract-first with written feature specs. The extra upfront work is exactly the
discipline microservices need, and it is a strong interview topic.

## Consequences

- Easier: generating clients for service-to-service calls (phase 4); contract tests (phase 8).
- Harder: every API change touches the YAML first. Accepted, because that is the point.
- Generated code lives in `target/` and is never edited or committed.

## Interview angle

**Q:** Contract-first or code-first: which do you prefer and why?
**A:** It depends on how many consumers the API has. With multiple services depending
on an API, contract-first lets consumers work in parallel and catches breaking
changes at review time instead of in production. For a single internal service,
code-first is faster and fine.

**Q:** How do you stop a service from breaking its consumers?
**A:** Treat the contract as versioned: additive changes (new optional fields) are
allowed; removing or renaming needs a new version (`/v2`). Back it with contract
tests (e.g. Spring Cloud Contract or Pact) in CI so a breaking change fails the build.

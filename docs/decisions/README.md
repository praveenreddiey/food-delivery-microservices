# Decision records

Each file records **one** significant choice: what we picked, what we could have
picked instead, the trade-offs, and how to talk about it in an interview.
This format is called an *Architecture Decision Record* (ADR).

## Why keep them

- Six months from now, "why did we do it this way?" has an answer.
- Each record is a ready-made interview story: problem → options → choice → trade-off.

## Rules

- File name: `NNNN-short-title.md`, numbered in order, copied from [_template.md](_template.md).
- **Status:** `Proposed` → `Accepted`, or later `Superseded by NNNN`.
  Never rewrite an accepted record. Write a new one that supersedes it, because
  the history of changed minds is part of the learning.
- Write one when choosing between real alternatives (a broker, a pattern, a
  library). Not for naming or formatting, which live in `docs/conventions.md`.

## Index

| # | Decision | Status |
|---|---|---|
| [0001](0001-spec-driven-contract-first.md) | Spec-driven, contract-first development | Superseded by 0005 (code generation only) |
| [0002](0002-database-per-service.md) | One database per service | Accepted |
| [0003](0003-sync-and-async-communication.md) | HTTP for queries and commands that need an answer, events for facts | Accepted |
| [0004](0004-kafka-as-message-broker.md) | Kafka as the message broker | Proposed |
| [0005](0005-hand-written-controllers.md) | Hand-written controllers, contract kept as the design | Accepted |

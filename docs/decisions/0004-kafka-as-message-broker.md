# 0004: Kafka as the message broker

- **Status:** Proposed (waiting for maintainer decision)
- **Date:** 2026-11-29
- **Roadmap phase:** 6

## Context

From phase 6, services publish events (`OrderPaid`) that others consume
(Delivery assigns a rider). We need a broker between them.

## The concept in plain words

There are two families of brokers:

- **Message queue (RabbitMQ):** a mailbox. A message is delivered to a consumer,
  acknowledged, then **deleted**. The broker does the smart routing.
- **Event log (Kafka):** an append-only, ordered log, split into **partitions**.
  Messages are **kept** for a retention period whether read or not; each consumer
  group tracks its own position (offset) and can rewind to replay.

## Options considered

| Option | Gains | Costs | Better choice when... |
|---|---|---|---|
| **Apache Kafka (KRaft mode)** | Replayable log; new consumers can read history; very high throughput; ordering per partition key (e.g. per order); industry standard for event-driven systems | Heavier to run; more concepts (partitions, offsets, consumer groups, rebalancing); dead-letter handling is done in the client, not the broker | Events are facts many services consume, possibly later (our case) |
| RabbitMQ | Simple to run; flexible routing (exchanges); built-in dead-letter queues and per-message acknowledgment | Messages gone once consumed: no replay; lower throughput at large scale | Task queues and work distribution, complex routing |
| Cloud-managed (AWS SQS/SNS, GCP Pub/Sub) | No servers to operate | Ties the project to a cloud; costs money; can't run fully offline | Production on that cloud |
| Redis Streams | Already likely in the stack for caching; lightweight | Smaller ecosystem; durability and tooling weaker than Kafka | Small systems already using Redis |

## Decision

Proposed: Kafka. Its replayable log makes the outbox pattern, choreography and
"events as facts" concrete, and its partitions and consumer groups mirror the
scaling ideas from load balancing.

## Consequences

- Easier: adding a new consumer later (e.g. a notifications service) that reads past events.
- Harder: more to run locally (one Kafka container in KRaft mode keeps it manageable);
  must learn offset commits and partition keys.

## Interview angle

**Q:** Kafka vs RabbitMQ?
**A:** RabbitMQ is a message queue: smart broker, messages deleted after
acknowledgment, great for task distribution and routing. Kafka is a distributed log:
messages are retained and replayable, consumers track offsets, built for high
throughput event streaming. Use RabbitMQ for work queues, Kafka for event streams.

**Q:** How does Kafka guarantee ordering?
**A:** Only within a partition. Messages with the same key go to the same partition,
so using `orderId` as the key keeps all events of one order in order.

**Q:** What delivery guarantee does Kafka give, and what does that mean for consumers?
**A:** By default at-least-once, so consumers may see duplicates and must be
idempotent (e.g. record processed event IDs). Exactly-once exists within Kafka
transactions but doesn't extend to external side effects like a database write.

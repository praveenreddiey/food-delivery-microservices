# Plan for feature NNN: <Feature name>

- **Spec:** [spec.md](spec.md)
- **Contract:** `contracts/<service>/openapi.yaml` (operations: `<operationId>`, ...)

## Approach

<How the feature is built, in a few paragraphs. Name the packages/classes that are
added or changed and where they live.>

## Data model

<New/changed tables and the Flyway migration file names.>

## Interactions with other services

<Synchronous calls, events published/consumed, and what happens when the other
service is down or slow. "None" is a valid answer.>

## New dependencies

| Dependency | Pinned version | Why it is needed (vs. writing it ourselves) |
|---|---|---|

## Config

<New config keys, their env var names and defaults.>

## Risks and trade-offs

<What could go wrong, what we chose not to do and why.>

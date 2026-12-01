# Spec-driven workflow

Nothing is implemented until it is specified. Two kinds of spec drive the code:

1. **Feature spec** (`specs/<NNN>-<feature-name>/`): *what* we build and *why*,
   in plain language, with testable acceptance criteria.
2. **API contract** (`contracts/<service>/openapi.yaml`): the exact REST interface,
   machine-readable and written before the code. Controllers and records are
   hand-written to match it, and tests check the behaviour.

The feature spec says "a customer can browse a restaurant's menu"; the contract
says `GET /v1/restaurants/{restaurantId}/menu-items → 200 MenuItemPage`.

## The five steps

```
 1. spec.md  ──▶  2. contract  ──▶  3. plan.md  ──▶  4. tasks.md  ──▶  5. implement
   (what/why)     (openapi.yaml)     (how)           (ordered steps)    (code + tests)
      ▲                                                                     │
      └──────────── spec is wrong? fix the spec first, then the code ───────┘
```

| Step | Output | Gate before moving on |
|---|---|---|
| 1. Specify | `specs/NNN-name/spec.md` | Maintainer approves. No open `[NEEDS CLARIFICATION]` markers. |
| 2. Contract | `contracts/<service>/openapi.yaml` updated | Reviewed by the maintainer. Every acceptance criterion that touches the API maps to an operation. |
| 3. Plan | `specs/NNN-name/plan.md` | Maintainer approves. Lists new dependencies with justification. |
| 4. Tasks | `specs/NNN-name/tasks.md` | Each task is small (one commit) and names its test. |
| 5. Implement | Code, tests, docs | All acceptance criteria covered by passing tests. |

Steps 1 and 3 are the **sign-off points**. An agent stops and waits for the
maintainer there.

## Rules

- **The spec wins.** If code and spec disagree, either the code is a bug or the
  spec is outdated. Fix the spec in the same branch, never silently diverge.
- **Contract changes are breaking by default.** Removing or renaming a field, or
  changing a type, needs a new API version (`/v2/...`). Adding optional fields
  is allowed in place.
- **Contract first, then code.** Nothing generates or enforces the match, so a change
  to a path or field updates the YAML, the code and the tests in the same commit.
- **Acceptance criteria are test names.** Each criterion `AC-3: returns 404 when
  restaurant does not exist` becomes a test with that behavior in its name.
- **One feature, one branch:** `feature/NNN-feature-name`.

## Numbering

Features are numbered in the order they are specified: `001-restaurant-catalog`,
`002-gateway-routing`, ... The number never changes, even if the feature is dropped
(mark its spec `Status: Dropped` instead of deleting it).

## Templates

Copy from [`specs/_templates/`](../specs/_templates/) to start a feature.

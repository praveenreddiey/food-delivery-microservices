# AGENTS.md

This file gives instructions to any AI coding agent working in this repository.
The primary goal: **long-term maintainability by a human, not just working code.**
Optimize for the next person reading this in 6 months with zero context — that person is probably me.

This is also a **learning project** for microservices, built partly to prepare
for interviews. Prefer the approach that makes the concept visible and
understandable over the shortest one.

## Teaching mode (always on)

The maintainer is learning while building. Every step teaches, not just delivers:

- **Explain the concept** a change introduces, in plain words, before or while
  building it. Assume it is the first time the maintainer has seen it.
- **Give the why:** which problem it solves here, in this project.
- **Give alternatives and trade-offs:** at least one realistic alternative, and
  what we gain and lose with each choice. Say when the alternative would be the
  better pick.
- **Add the interview angle:** 2–3 questions an interviewer would ask about it,
  with short model answers.
- **Record decisions** that pick between real alternatives as a decision record in
  [docs/decisions/](docs/decisions/) (see its README). Code comments link to the
  decision record instead of repeating it.
- Keep explanations short and concrete, tied to this codebase, not generic textbook text.

## 0. Read these first

| Doc | What it fixes |
|---|---|
| [docs/architecture.md](docs/architecture.md) | Services, ports, data ownership, repo layout |
| [docs/spec-driven-workflow.md](docs/spec-driven-workflow.md) | How every feature is specified, planned and built |
| [docs/conventions.md](docs/conventions.md) | Stack, package layout, naming, REST, config, logging |
| [docs/error-handling.md](docs/error-handling.md) | The one error-handling approach |
| [docs/roadmap.md](docs/roadmap.md) | Phases and what each one teaches |
| [docs/decisions/](docs/decisions/) | Why each major choice was made, alternatives, trade-offs, interview questions |

**Spec-driven:** no feature code without an approved `specs/NNN-name/spec.md`, an
updated `contracts/<service>/openapi.yaml`, and an approved `plan.md`. Stop and
wait for the maintainer at the spec and plan sign-off points.

## 1. Before writing code

- If a requirement is ambiguous, ASK. Do not silently guess and pick an interpretation.
- If a change affects architecture (new folder, new pattern, new dependency), state that explicitly before doing it.
- Check for existing utilities/patterns before creating a new one. Do not duplicate logic that already exists elsewhere in the repo.
- Prefer the smallest change that solves the problem. Do not refactor unrelated code "while you're in there" unless asked.
- If you're more than ~30 minutes into open-ended exploration (reading code, tracing logic, searching for the right place to make a change) without having started the actual change, stop. Report what you've found so far and what you're planning to do next, rather than continuing to dig indefinitely.

## 2. Project structure

- Follow the existing folder structure (see `docs/architecture.md` and `docs/conventions.md`). Do not introduce a second competing structure.
- One clear location for: config, constants, types/interfaces, business logic, API/routes, tests.
- Related logic stays together. Don't scatter one feature across unrelated files for "cleanliness."

## 3. Naming

- Descriptive names, no abbreviations (`userAuthToken`, not `uat`).
- Functions = verbs (`calculateTotal`). Variables = nouns.
- Follow the naming table in `docs/conventions.md`; never mix conventions within the same file.

## 4. Code shape

- One responsibility per function. If describing a function needs "and," split it.
- Soft ceiling: ~300–400 lines per file. Split when a file grows past this.
- Max ~3 levels of nesting — extract nested logic into named functions instead.
- No clever one-liners that require a comment to decode. Explicit beats clever.

## 5. Comments & docs

- Comment WHY, not WHAT. The code should already say what it does.
- Every public class/method gets a short Javadoc: purpose, params, return, edge cases.
- Update the relevant README/doc/spec when you change how a module works or connects to others — don't leave docs stale.

## 6. Config & secrets

- No hardcoded values, ever. All config via env vars or a config file.
- No magic numbers/strings duplicated across files — centralize as named constants.
- Never commit secrets, API keys, or credentials.

## 7. Errors & logging

- Follow `docs/error-handling.md` exactly. Do not invent a second approach.
- Error messages must be specific and actionable, not generic ("Something went wrong" is not acceptable).
- Use structured logging with context, not scattered print statements. Remove debug logs before finishing.

## 8. Testing

- New features/functions need at least a basic test. Every acceptance criterion in the spec has a test.
- Test names describe behavior ("returns 401 when token expired"), not implementation.
- Test file structure mirrors source structure.
- Run the existing test suite before declaring a task done. Do not break existing tests.
- Don't test trivial code for the sake of coverage: simple getters/setters, framework boilerplate, or one-line pass-throughs with no logic don't need dedicated tests. Focus tests on actual behavior and edge cases.

## 9. Dependencies

- Justify any new dependency in the feature's `plan.md` and in your summary — don't add a library for something a few lines of code could do.
- Check the dependency isn't already available in the project before adding it.
- Pin versions; don't introduce unpinned/floating versions.

## 10. Git & commits

- Small, focused commits. One logical change per commit.
- Commit messages explain what + why, not just "fix bug."
- Never leave commented-out dead code — delete it, git history preserves it.
- Don't mix formatting-only changes with logic changes in the same commit.
- Branch names: `feature/NNN-feature-name`, matching the spec folder.

## 11. Scalability

- Design for the current requirement — don't over-engineer for hypothetical future needs.
- Avoid tight coupling: depend on contracts (OpenAPI/events), never another service's internals or database.
- Add abstraction on the second real use case, not preemptively on the first.

## 12. Definition of done

Before marking any task complete, confirm:
- [ ] Code follows the structure/naming/patterns in `docs/`
- [ ] Spec, contract and code agree; spec status updated
- [ ] No hardcoded values or dead code left behind
- [ ] Relevant tests added and passing (`mvnw verify`)
- [ ] Docs/README updated if behavior or structure changed
- [ ] Summary of changes explains *why*, not just *what*

## 13. When in doubt

Stop and ask the maintainer rather than making an assumption that's expensive to unwind later.

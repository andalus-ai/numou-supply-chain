# Agent guidance

This repository provides reusable Numou supply-chain capabilities. Preserve bounded-context ownership and reuse existing Numou Core or sibling capability contracts before adding abstractions.

## Required reading

- [Module catalog](docs/MODULE-CATALOG.md): module responsibilities, ownership exclusions, and dependency rules.
- [Roadmap](docs/ROADMAP.md): planned work only; verify implementation and CI before treating a milestone as complete.
- The relevant module README, SPI, domain, application, adapter, and tests before changing behavior.

## Change policy

- Keep domain code framework- and persistence-neutral; place I/O behind SPI/adapter boundaries.
- Do not duplicate shared identity, tenant, money, unit-of-measure, audit, event, workflow, or security primitives.
- Preserve tenant isolation, idempotency, concurrency safety, durable audit/outbox behavior, and explicit recovery semantics.
- Add regression tests for changed invariants, including PostgreSQL integration tests for database-specific concurrency or migration behavior.
- Avoid unrelated refactors and new modules until ownership is recorded in the catalog.
- Do not claim tests passed unless they were actually executed. Report unavailable local dependencies and unexecuted integration tests clearly.
- Use a feature branch and open a pull request; do not push implementation commits directly to `main`.

Keep this file concise. Detailed design belongs in `docs/` and module-specific documentation.

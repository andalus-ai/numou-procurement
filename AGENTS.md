# Agent guidance

This repository owns the Numou Procurement bounded context. Preserve domain ownership and reuse Numou Foundation and sibling capability contracts rather than copying their models.

## Required reading
- [Module catalog](docs/MODULE-CATALOG.md): module responsibilities and dependency rules.
- [Architecture](docs/ARCHITECTURE.md): hexagonal boundaries, lifecycle ownership, and integration contracts.
- [Roadmap](docs/ROADMAP.md): planned work only; verify implementation and CI before claiming completion.
- Read the relevant domain, application, SPI, adapters, and tests before changing behavior.

## Change policy
- Keep domain code framework- and persistence-neutral; keep I/O behind explicit ports and adapters.
- Enforce tenant scope at application and persistence boundaries.
- Preserve idempotency, concurrency safety, durable audit/outbox semantics, and replay/reconciliation.
- Reuse canonical Numou Money, Party/Organization, Product, Budget, Finance, Workflow, Security, and Audit capabilities.
- Do not introduce duplicate supplier master data, budget ledgers, accounts payable, inventory balances, or warehouse receiving execution.
- Add regression tests for changed invariants; do not claim tests passed unless actually executed.
- Use feature branches and pull requests; do not push implementation commits directly to main.

Keep this file concise. Detailed design belongs in docs.

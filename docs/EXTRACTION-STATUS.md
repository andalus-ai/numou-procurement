# Extraction Status

## Source and migration

Source: `andalus-ai/numou-supply-chain/purchasing/`.

Migrated into this repository:
- `numou-purchasing-domain`
- `numou-purchasing-spi`
- `numou-purchasing-application`
- Existing Java sources, module READMEs, Maven POMs, and unit tests (38 files across the three modules).

The three module parent POMs point to the new `numou-procurement` aggregator. The root aggregator inherits the published Numou Framework parent using the same external-parent pattern as `numou-finance`.

## Verification status

- Maven build and tests have **not** been executed or verified in this work.
- CI has not yet been configured or observed.
- Production persistence adapters and database migrations are not present in the migrated purchasing subtree.
- Production API/runtime composition is not present.
- Sourcing, RFQ/RFP/tender, quotations and bid evaluation are not implemented in the migrated subtree.
- The shared parent declaration is structurally consistent with the Finance repository; artifact resolution and reactor compilation remain unverified.

The source repository has not been modified or stripped. Keep it as the compatibility copy until target build, tests and consumers are verified.

## Aggregate and boundary audit

See [Aggregate Audit](AGGREGATE-AUDIT.md) for detailed findings and the target design.

Key findings:
- Requisition and PO aggregates have only a minimal lifecycle and lack amendment, cancellation and several approval/acknowledgement transitions.
- PO received quantities and `GoodsReceipt` currently blur Procurement reconciliation with Warehouse physical receiving. Reframe these as supplier/PO reconciliation driven by Warehouse receipt results.
- Inventory remains the owner of accepted stock movements and balances; Procurement must not write them.
- Domain event collections use `Object` and need typed, versioned contracts and durable outbox publication.
- Application-level existence checks and receipt replay checks require adapter-enforced tenant-scoped uniqueness and concurrency guarantees.
- VendorContract and associated contract value objects still need review against shared Contract/Party ownership.


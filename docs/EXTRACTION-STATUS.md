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

- Maven build and tests have not yet been observed passing in GitHub Actions.
- A JDK 21 CI workflow now bootstraps the pinned Numou Core parent/Foundation contracts before verifying the Procurement reactor.
- Production persistence adapters and database migrations are not present in the migrated purchasing subtree.
- Production API/runtime composition is not present.
- Sourcing, RFQ/RFP/tender, quotations and bid evaluation are not implemented in the migrated subtree.
- CI workflow presence is not equivalent to a passing build; record the run result after GitHub executes it.

The source repository has not been modified or stripped. Keep it as the compatibility copy until target build, tests and consumers are verified.

## Aggregate and event implementation

- Requisition and PO aggregates now retain `List<DomainEvent>`, not `List<Object>`.
- Procurement events implement `ProcurementDomainEvent`, whose schema version currently starts at 1. Schema version is separate from aggregate revision.
- PO supplier dispatch and receipt reconciliation now emit typed events.
- Requisition and PO aggregates reject duplicate line identifiers.
- Aggregate event draining remains in-memory. No durable outbox or automatic event publisher is implemented yet.
- The Procurement SPI now owns a schema-versioned WarehouseReceiptResult inbound DTO; Procurement imports no Warehouse implementation classes.
- PurchaseOrderService validates tenant-scoped PO lookup, ledger, PO line and item reference, then reconciles accepted quantity only. Zero-accepted results do not create Procurement receipts.
- The source event ID is the receipt idempotency key in the current use case. Production adapters still need durable inbox uniqueness and atomic PO/receipt persistence.
- Warehouse event publication/adapter and end-to-end delivery are not implemented. Procurement does not post stock; Inventory remains stock-ledger owner.

See [Aggregate Audit](AGGREGATE-AUDIT.md) for domain findings and target design.

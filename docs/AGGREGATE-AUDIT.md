# Procurement Aggregate Audit

Audit scope: the extracted `PurchaseRequisition`, `PurchaseOrder`, `PoLine`, and `GoodsReceipt` domain types, plus the current purchase-order application use case and persistence ports.

This is a source-level design audit, not a claim that the code has passed a build or runtime test.

## Findings

### Critical — receipt execution crosses the bounded-context boundary

`PurchaseOrder.recordReceipt` mutates received quantities and PO receiving status directly. `PurchaseOrderService.receive` creates a `GoodsReceipt` and updates the PO in one local purchasing unit of work.

That conflates at least three facts:
- Warehouse performed a physical receipt/inspection/putaway operation.
- Inventory accepted a quantity into its authoritative stock ledger.
- Procurement reconciled a supplier delivery against a PO line.

Procurement may own the third fact, but it must not become the system of record for physical receiving or stock quantity. Replace the current direct receiving command with a reconciliation use case driven by a durable, versioned Warehouse/Inventory receipt-confirmation contract. Keep the PO's ordered/accepted/rejected/short-shipped reconciliation quantities as procurement-side commercial facts only when their meaning is explicitly defined. Do not have Procurement write Inventory balances.

### High — aggregate event typing and delivery guarantees

Both aggregates keep `List<Object>` domain events and expose destructive `pullDomainEvents()`. This loses compile-time event contracts and makes reliable publication dependent on callers correctly draining an in-memory list.

Introduce a typed domain-event abstraction with stable event identity, tenant and aggregate identity, schema version, occurrence time, and correlation/causation metadata. Persist events atomically through an outbox in a production adapter; publication and consumer delivery must be retryable and idempotent. Domain aggregates should not perform I/O.

### High — concurrency and idempotency are only adapter promises

`PurchaseOrderService.receive` checks for a duplicate receipt before and inside the unit of work, but the SPI has no explicit expected aggregate version or conditional update contract. The comments require a unique receipt key and concurrency control, but there is no adapter or migration implementing either.

Define repository semantics for optimistic concurrency (or an equivalent lock), enforce unique `(tenant_id, receipt_id)`, and test simultaneous receipt/replay attempts. The in-memory service-level recheck alone does not close a concurrent insert race.

### High — requisition and PO invariants are incomplete

- `PurchaseRequisition.addLine` and `PurchaseOrder.addLine` do not reject duplicate line IDs.
- `PoLine` validates positive quantities but does not define precision/scale or unit-of-measure semantics.
- PO totals sum Money values without an explicit aggregate-level single-currency invariant.
- The empty-total fallback hardcodes IDR, making currency a hidden default rather than an explicit procurement policy.
- Requisition/PO transitions have no explicit reject, cancel, expire, or close lifecycle, nor documented transition matrix.
- PO approval does not preserve an approval decision/reference or enforce separation-of-duties policy; authorization belongs in the application/policy boundary, while the aggregate should preserve the decision facts it needs.

Add tests for duplicate IDs, mixed currencies, quantity precision/UOM, invalid transitions, repeated commands, and tenant-scoped retrieval.

### Medium — receipt time and deterministic domain behavior

`GoodsReceipt` captures `Instant.now()` internally. This makes replay and deterministic tests harder and mixes a source timestamp with local processing time. Prefer an explicit, validated occurrence timestamp from the trusted receipt-confirmation contract; retain a separate received/recorded timestamp where needed.

### Medium — purchasing identity and finance coupling

The aggregates carry `ledgerId` and `vendorId` as unqualified strings. Verify whether `ledgerId` is truly a procurement partition/context key or an accounting-ledger reference; do not make Procurement depend on Finance ledger ownership merely because the extracted model carried it. Supplier identity should reference canonical Party/Organization identity, not create a competing vendor master.

## Recommended implementation order

1. Define versioned Warehouse/Inventory receipt-confirmation contracts and a procurement reconciliation command; remove physical-receipt ownership from Procurement.
2. Introduce typed domain events and outbox-facing application ports.
3. Define repository versioning, unique idempotency constraints, and transaction semantics; add adapter and concurrency tests.
4. Tighten aggregate invariants and transition tests.
5. Review VendorContract and supplier references against canonical Party/Contract ownership before expanding contract features.

## Ownership rules

- Warehouse owns physical receiving, inspection, putaway, and warehouse task execution.
- Inventory owns accepted stock movements, balances, and stock ledger.
- Procurement owns requisition, sourcing/award, PO commitments, and commercial reconciliation against supplier commitments.
- Finance owns accounts payable, invoice liability, payment, and accounting ledgers.
- Shared Party/Organization owns supplier identity.

# Purchasing Aggregate Audit

**Scope:** the extracted `numou-purchasing-domain` and `numou-purchasing-application` code as present on `main`.

**Status:** source audit completed; findings are not a claim that the aggregates are production-ready. No persistence adapter or runtime was found in the extracted modules, and no Maven build/test result is asserted here.

## 1. Ownership decision

| Concept | Owning context | Procurement responsibility |
|---|---|---|
| Purchase requisition | Procurement | Own request for an external purchase, its lines, approvals and sourcing disposition |
| RFx / tender / quotation / bid / award | Procurement | Own supplier competition and award lifecycle |
| Purchase order | Procurement | Own the commercial commitment sent to a supplier |
| Supplier legal identity | Party / Organization | Store a stable party reference; do not recreate the supplier master here |
| Budget authorization and balance | Budget | Request an authorization decision and retain its reference/result |
| Physical receipt, inspection, putaway | Warehouse | Execute work and publish accepted/rejected quantity facts |
| Stock balance and stock movement ledger | Inventory | Record accepted stock movements under Inventory's own rules |
| Supplier invoice, AP liability and payment | Finance | Match invoice/receipt/PO references and own liability/payment |

A procurement receipt record is not a warehouse receiving task and is not an inventory movement.

## 2. Findings in the current implementation

### PurchaseRequisition

- The aggregate supports draft -> submitted -> approved and prevents empty submission.
- It has no explicit rejection, withdrawal, cancellation, amendment or resubmission model.
- It has no line identity uniqueness check; duplicate line IDs can be added.
- It stores tenant, ledger and department as untyped strings. The ledger field needs an explicit business meaning and should not silently become a budget or accounting-ledger ownership claim.
- Approval is a direct state transition. It does not reference an approval policy/decision, actor authorization, delegation, segregation-of-duties or budget authorization result.
- Requisition events are accumulated as `List<Object>`; event payloads are not a durable publication contract.
- The application service performs read/check/save without a unit-of-work or optimistic concurrency contract. Concurrent creation can pass the existence check unless the adapter enforces a tenant-scoped unique key.

### PurchaseOrder

- The aggregate supports draft -> approved -> sent-to-vendor and partial/full receipt states.
- It does not model supplier acknowledgement, rejection, cancellation, amendment/versioning, closure, or explicit overdue/late states.
- Approval and sending are not accompanied by complete transition events in the current model.
- Line IDs are not checked for uniqueness.
- `totalAmount()` relies on Money addition to reject incompatible currencies; the aggregate should make currency consistency explicit and tested.
- The aggregate stores `receivedQuantity` in each PO line and changes it through `recordReceipt`. That can be valid as a procurement reconciliation projection, but it must not be the authoritative record of physical receiving or stock.
- Receipt updates currently mutate the PO aggregate directly from the application service's receipt command. The command must be renamed/reframed as supplier/PO receipt reconciliation and driven by a Warehouse-originated, identified receipt/inspection result. It must not claim to perform receiving or inventory posting.
- A PO needs a stable link to its originating requisition and, later, award/quotation and budget authorization references.

### GoodsReceipt and PurchaseOrderService

- `GoodsReceipt` is created from a caller-supplied quantity and actor and timestamps itself with `Instant.now()`. It does not capture a warehouse receipt/task ID, inspection disposition, accepted/rejected quantities, source event ID, or idempotency/correlation metadata.
- The service does implement a useful receipt-ID replay check and a unit-of-work around PO update plus receipt persistence.
- Correct concurrent idempotency still depends on adapter-enforced unique constraints and transaction isolation; no adapter or database migration currently demonstrates those guarantees.
- The service does not show transactional outbox publication of aggregate events. Draining in-memory events after a save is not a substitute for a durable outbox.
- The PO and receipt writes being in one unit of work is appropriate for a procurement reconciliation transaction, but Warehouse and Inventory must not be called as if they share that local transaction.

### Domain events and identifiers

- Domain event collections are typed as `Object`, weakening compile-time contracts and making event evolution difficult.
- Events need explicit schema versions, stable aggregate identity, tenant context, occurrence time, correlation/causation, and a documented compatibility policy.
- Aggregate IDs, tenant IDs, party IDs, product references, UOM references and approval decision references should be aligned with canonical Numou contracts. Do not duplicate canonical master data or introduce a second Money/UOM implementation.

## 3. Required target design

1. **Requisition aggregate:** own requested need, requested quantities/UOM, justification, requester/organizational scope, lifecycle, approval decision references and sourcing disposition. Keep budget balances and workflow policy external.
2. **Sourcing/award:** create a sourcing case from approved requisition lines; preserve traceability from requisition -> sourcing event -> offers -> evaluation -> award -> PO.
3. **Purchase order aggregate:** own supplier commitment, commercial lines/prices/taxes/terms, supplier acknowledgement, amendments, cancellation and commitment status. Store external references to supplier party, award, budget authorization and originating requisition.
4. **Warehouse receipt facts:** consume a versioned Warehouse result identified by warehouse receipt/task and line. Preserve accepted, rejected, damaged and short quantities distinctly. Procurement reconciles those facts against the PO; it does not perform physical receiving.
5. **Inventory posting:** Inventory independently decides and records stock movements from accepted Warehouse facts. Procurement stores references/status needed for commercial reconciliation, not stock balances.
6. **Finance matching:** publish PO commitment and reconciled receipt references for Finance matching. Finance owns supplier invoices, AP liability and settlement.
7. **Reliability:** use tenant-scoped unique constraints, optimistic concurrency/version checks, idempotent command/event handling, transactional outbox, durable audit and integration tests. Cross-context workflows use asynchronous contracts/sagas, not distributed database transactions.

## 4. Next implementation sequence

- [ ] Define typed ID/value-object boundary using existing Numou Foundation contracts.
- [ ] Add requisition and PO aggregate invariant tests (duplicate lines, currency, invalid transitions, amendment/cancellation, tenant scope).
- [ ] Replace `List<Object>` with a typed domain-event abstraction and versioned event records.
- [ ] Separate PO receipt reconciliation from Warehouse execution; introduce a Warehouse receipt-result input contract with stable source identity and dispositions.
- [ ] Add requisition -> sourcing -> award -> PO traceability.
- [ ] Add persistence adapters, migrations, unique constraints, optimistic locking and outbox only after the aggregate contracts stabilize.
- [ ] Add contract/integration tests with Warehouse, Inventory, Budget and Finance without sharing their persistence models.

## 5. Verification boundary

The source inspection establishes the findings above. It does **not** establish compilation, passing tests, runtime behavior, persistence correctness or production readiness. The shared parent declaration matches the pattern in `numou-finance` and uses the published `numou-framework` parent; actual Maven resolution still requires the configured artifact repository credentials and a successful reactor build.

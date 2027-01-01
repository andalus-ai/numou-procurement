# Procurement Roadmap

Current extracted code is a starting point, not a production-ready procurement suite.

## Phase 1 — Extraction
- [x] Establish independent repository and domain boundary.
- [x] Migrate existing purchasing source modules and tests.
- [ ] Validate target Maven reactor build and CI.
- [ ] Migrate consumers and remove the source-repository compatibility copy only after compatibility verification.

## Phase 2 — Domain correctness
- [x] Complete source audit of requisition, PO, receipt and event boundaries (see [Aggregate Audit](AGGREGATE-AUDIT.md)).
- [x] Replace aggregate `Object` event collections with the typed Numou `DomainEvent` contract and procurement schema version.
- [x] Emit events for PO supplier dispatch and PO receipt reconciliation transitions.
- [x] Reject duplicate line identifiers in requisition and purchase-order aggregates.
- [ ] Correct requisition lifecycle: rejection, withdrawal, amendment, resubmission and approval decision references.
- [ ] Correct PO lifecycle: supplier acknowledgement, amendments/versioning, cancellation and closure.
- [x] Define a Procurement-owned, versioned inbound contract for Warehouse receipt/inspection results.
- [x] Reconcile only accepted Warehouse quantities against PO lines; preserve rejected quantities as Warehouse-owned facts.
- [ ] Implement Warehouse-owned receipt/inspection event publication and its Procurement adapter.
- [ ] Add durable, tenant-scoped Procurement inbox/idempotency and transactional PO+receipt persistence.
- [ ] Separate Warehouse physical receipt execution from Procurement PO receipt reconciliation and Inventory stock posting.
- [ ] Align tenant, organization, Money, UOM, Party and Product references with canonical contracts.

## Phase 3 — Production adapters
- [ ] Persistence adapters and migrations with tenant-scoped uniqueness, optimistic concurrency and transaction guarantees.
- [ ] Transactional outbox and durable audit integration.
- [ ] PostgreSQL integration tests and architecture tests.
- [ ] Optional API/runtime composition modules.

## Phase 4 — Procurement capabilities
- [ ] Sourcing plans and supplier discovery integration.
- [ ] RFx: RFI, RFQ, RFP and tender workflows.
- [ ] Supplier quotations, bid submission, evaluation and award.
- [ ] Requisition -> sourcing -> award -> purchase-order traceability.
- [ ] Procurement-specific contracts/framework agreements, aligned with shared Contract capabilities.
- [ ] Approval policies and segregation of duties through shared governance/workflow.

## Phase 5 — Enterprise
- [ ] Category and strategic sourcing.
- [ ] Supplier performance and risk signals without duplicating supplier master.
- [ ] Multi-currency/tax integration through Money and Finance.
- [ ] Three-way matching integration using Procurement commitments, Warehouse receipt facts and Finance invoices; Inventory remains stock-ledger owner.
- [ ] Spend analytics and classification.

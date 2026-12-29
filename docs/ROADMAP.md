# Procurement Roadmap

Current extracted code is a starting point, not a production-ready procurement suite.

## Phase 1 — Extraction
- [x] Establish independent repository and domain boundary.
- [ ] Migrate existing purchasing source modules and tests.
- [ ] Validate target build and CI.
- [ ] Remove source-repository copy only after consumer migration and compatibility verification.

## Phase 2 — Domain correctness
- [ ] Audit requisition and PO aggregate invariants and transitions.
- [ ] Define amendments, cancellation, acknowledgements and approval segregation.
- [ ] Correct receipt semantics: over/under receipt, partial receipt, rejection, returns and reconciliation.
- [ ] Align tenant, organization, Money, UOM and product references with canonical contracts.
- [ ] Replace untyped event collections with typed, versioned events.

## Phase 3 — Production adapters
- [ ] Persistence adapters and migrations with tenant-scoped uniqueness/concurrency.
- [ ] Transactional outbox and durable audit integration.
- [ ] PostgreSQL integration tests and architecture tests.
- [ ] Optional API/runtime composition modules.

## Phase 4 — Procurement capabilities
- [ ] Sourcing plans and supplier discovery integration.
- [ ] RFx: RFI, RFQ, RFP and tender workflows.
- [ ] Supplier quotations, bid submission, evaluation and award.
- [ ] Purchase order amendments and supplier acknowledgements.
- [ ] Procurement-specific contracts/framework agreements.
- [ ] Approval policies and segregation of duties through shared governance/workflow.

## Phase 5 — Enterprise
- [ ] Category and strategic sourcing.
- [ ] Supplier performance and risk signals without duplicating supplier master.
- [ ] Multi-currency/tax integration through Money and Finance.
- [ ] Three-way matching integration with Warehouse/Inventory receipt facts and Finance invoices.
- [ ] Spend analytics and classification.

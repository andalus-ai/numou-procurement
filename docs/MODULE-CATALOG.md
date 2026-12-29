# Procurement Module Catalog

This catalog is the ownership reference for this repository. It distinguishes extracted modules from planned capabilities.

## Repository boundary
Numou Procurement owns the lifecycle by which an organization identifies a purchasing need, evaluates sources and offers, selects suppliers, establishes purchasing commitments, and manages procurement-side commercial obligations.

It does not own supplier/party master identity, budget planning or balances, accounts payable, inventory quantities, physical warehouse execution, transportation, or commercial sales orders.

## Initial modules to extract
| Module | Responsibility | Must not own |
|---|---|---|
| `numou-purchasing-domain` | Requisitions, purchase orders, procurement events, goods-receipt references, procurement-specific supplier agreement concepts | Supplier master, general contract platform, AP, inventory ledger |
| `numou-purchasing-spi` | Persistence and unit-of-work ports | Persistence implementation or framework bootstrapping |
| `numou-purchasing-application` | Tenant-scoped requisition and PO use cases | HTTP, SQL, inventory movement, supplier master |

## Planned capability boundaries
| Capability | Intended owner |
|---|---|
| Requisition management | Procurement |
| Sourcing, RFx, RFQ, RFP and tenders | Procurement |
| Supplier quotations, bid evaluation and award | Procurement |
| Supplier qualification outcomes | Procurement, referencing canonical Party/Supplier identity |
| Purchase orders and amendments | Procurement |
| Procurement-specific agreements | Procurement |
| Physical receiving and inspection execution | Warehouse |
| Stock ledger and accepted inventory movements | Inventory |
| Budget authorization outcomes | Budget |
| Supplier invoice, AP and payment | Finance |
| Shared supplier identity and legal party data | Party/Organization |

A roadmap item is not an implemented capability. Do not infer sourcing or RFx support from its planned ownership.

## Dependency rules
- Domain depends only on approved shared primitives and concepts genuinely inside procurement.
- Application depends on domain and outbound ports, never concrete adapters.
- Adapters implement ports and own technology-specific details.
- Cross-context workflows use versioned contracts, durable events/outbox, idempotent consumers and reconciliation.
- No cross-context table access or shared database ownership.
- Procurement consumes Budget authorization outcomes; it does not maintain budget balances.
- Finance owns AP and settlement.
- Warehouse executes physical receiving; Inventory owns stock movements.

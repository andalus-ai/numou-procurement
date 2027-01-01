# Procurement Architecture

## Hexagonal structure
```text
numou-purchasing-domain
          ↑
numou-purchasing-application → numou-purchasing-spi
                                      ↑
                             infrastructure adapters
```
Domain contains procurement invariants and lifecycle state. Application implements use cases and tenant-scoped orchestration. SPI defines outbound persistence/integration ports. Adapters implement ports. Runtime composition wires adapters without moving business rules into composition.

## Aggregate ownership
- Requisition: internal purchasing need, lines, requester/department reference, estimated values and approval lifecycle. Not a budget reservation or supplier order.
- Purchase order: supplier-facing purchasing commitment, lines, approval, dispatch and receipt reconciliation. Not an inventory balance or AP invoice.
- Supplier agreement: procurement-specific commercial terms may live here; canonical supplier identity and general contract lifecycle remain external.

## Goods receipt boundary
The current source includes a GoodsReceipt record and PO received-quantity transition. This is procurement-side receipt reconciliation, not a complete warehouse receiving workflow. Warehouse owns physical receiving/inspection; Inventory owns accepted stock movements. Coordinate through durable idempotent contracts, not assumed distributed transactions.

## Integration
- Supplier identity: canonical Party/Organization references.
- Product and UOM: canonical Product/catalog references.
- Budget: request authorization and retain its outcome reference.
- Warehouse: consume receiving/inspection completion facts.
- Inventory: never write its tables or maintain stock balances.
- Finance: publish PO/receipt matching facts; Finance owns AP and payment.
- Audit, security and tenant: reuse Numou shared capabilities.

Production adapters require tenant-scoped uniqueness, optimistic locking or equivalent concurrency control, transactional outbox, idempotent command receipts, durable audit, retry classification and reconciliation.


### Warehouse receipt event consumer
Procurement accepts the payload contract `warehouse.receipt-inspection-completed.v1` through `WarehouseReceiptInspectionCompletedV1`. The contract intentionally excludes ledger identifiers: the application resolves the ledger from the tenant-scoped purchase order before invoking receipt reconciliation. Procurement receipt identity is the Warehouse receipt ID, while the source event ID remains the transport idempotency key and must be retained by a durable inbox adapter. The current application flow is not yet a durable inbox implementation; production delivery must atomically persist inbox completion with PO and receipt changes, including zero-accepted inspections.

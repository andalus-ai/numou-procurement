# Procurement Domain Boundaries

| Concern | Owner | Procurement interaction |
|---|---|---|
| Supplier legal identity and contacts | Party/Organization | Stable supplier reference |
| Procurement supplier qualification | Procurement capability | Qualification decision/history, referencing supplier identity |
| Product, SKU, UOM | Product | Stable product/unit references |
| Requisition and sourcing need | Procurement | Own |
| RFQ/RFP/tender and bid evaluation | Procurement | Own |
| Purchase order and supplier commitment | Procurement | Own |
| Procurement-specific agreement | Procurement | Own commercial terms |
| Budget planning and balances | Budget | Request authorization; retain outcome reference |
| Physical receiving and inspection | Warehouse | Consume execution results |
| Accepted stock movement and balance | Inventory | Consume accepted movement facts |
| Supplier invoice and AP | Finance | Supply PO and receipt matching references |
| Payment and settlement | Finance | Consume status/events |
| Transportation and shipment | Logistics | Consume dispatch/handoff contracts |

A PO receipt reconciliation is not a stock movement. Inventory records stock only through its own accepted movement contract after the warehouse/acceptance process.

## Warehouse receipt integration boundary

The purchasing SPI defines WarehouseReceiptResult as a Procurement-owned inbound contract. A Warehouse integration adapter maps a Warehouse-owned, versioned receipt/inspection event into this DTO; Procurement does not depend on Warehouse domain or application classes.

The contract carries tenant and ledger scope, stable source event identity, correlation, warehouse work/receipt references, PO/line references, item/UOM, accepted and rejected quantities, inspection actor, occurrence time and schema version. The source event ID is the Procurement receipt idempotency key and must remain unchanged across redelivery.

Procurement reconciles only acceptedQuantity against the PO line. A result with zero accepted quantity is valid but does not advance the PO. Rejected quantity remains a Warehouse quality/disposition fact. This integration does not post stock; Inventory remains responsible for accepted stock movements.

The DTO and consumer use case are implemented, but a Warehouse publisher/adapter and durable Procurement inbox/outbox persistence are not yet implemented. Do not treat the contract as an active end-to-end integration until those pieces exist.

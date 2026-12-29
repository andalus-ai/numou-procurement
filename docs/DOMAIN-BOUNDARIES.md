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

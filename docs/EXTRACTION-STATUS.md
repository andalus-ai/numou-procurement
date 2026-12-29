# Extraction Status

Source: `andalus-ai/numou-supply-chain/purchasing/`.

The source currently contains three Maven modules: purchasing domain, SPI and application, with unit tests. The source catalog identifies requisition, purchase-order and procurement lifecycle ownership.

Not yet verified or implemented in the extracted source:
- Sourcing, RFQ/RFP/tender, quotations and bid evaluation.
- Production persistence adapters and database migrations.
- Production API/runtime composition.
- CI/build execution in this target repository.

The source repository has not been modified or stripped. Keep it as the compatibility copy until target build, tests and consumers are verified.

Audit findings to address:
- GoodsReceipt and PO received quantities need explicit Warehouse/Inventory boundary semantics.
- VendorContract and associated contract value objects need review against shared contract/party ownership.
- Domain event collections use Object and need typed, versioned events.
- Adapter guarantees for uniqueness, concurrency, transactionality and event publication must be implemented and tested.

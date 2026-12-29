# Extraction Status

## Source and migration

Source: `andalus-ai/numou-supply-chain/purchasing/`.

Migrated into this repository:
- `numou-purchasing-domain`
- `numou-purchasing-spi`
- `numou-purchasing-application`
- Existing Java sources, module READMEs, Maven POMs, and unit tests (38 files across the three modules).

The child modules inherit from the local `numou-procurement` aggregator. The root aggregator now follows the canonical Numou repository convention and inherits from `tech.kayys.numou:numou-parent:0.1.0-SNAPSHOT`.

## Not yet verified or implemented

- Maven build and tests have not been executed in this environment.
- CI has not yet been configured or observed.
- Production persistence adapters and database migrations are not present in the migrated purchasing subtree.
- Production API/runtime composition is not present.
- Sourcing, RFQ/RFP/tender, quotations and bid evaluation are not implemented in the migrated subtree.

The source repository has not been modified or stripped. Keep it as the compatibility copy until target build, tests and consumers are verified.

## Audit findings

- GoodsReceipt and PO received quantities need explicit Warehouse/Inventory boundary semantics.
- VendorContract and associated contract value objects need review against shared contract/party ownership.
- Domain event collections use Object and need typed, versioned events.
- Adapter guarantees for uniqueness, concurrency, transactionality and event publication must be implemented and tested.

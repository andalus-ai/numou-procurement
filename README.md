# Numou Procurement

Numou Procurement owns the procurement lifecycle: requisitions, sourcing, supplier selection, purchasing commitments, purchase orders, and procurement-side reconciliation.

This repository currently contains the extracted purchasing domain, SPI, and application modules. It is an independent bounded context and lifecycle; it does not own supplier master identity, budget balances, accounts payable, inventory balances, or physical warehouse execution.

## Start here

- [Agent guidance](AGENTS.md)
- [Module catalog](docs/MODULE-CATALOG.md)
- [Architecture and boundaries](docs/ARCHITECTURE.md)
- [Domain ownership matrix](docs/DOMAIN-BOUNDARIES.md)
- [Extraction status](docs/EXTRACTION-STATUS.md)
- [Roadmap](docs/ROADMAP.md)

The extraction is not yet a production-complete procurement platform. Consult the extraction status and roadmap before assuming adapters, runtime APIs, sourcing workflows, or CI validation exist.

# Numou Procurement

Independent Procurement bounded context for reusable requisitioning, sourcing, supplier selection, purchase commitments and procurement reconciliation.

## Repository status

This repository contains the initial extraction of purchasing domain, SPI and application modules from `numou-supply-chain`. The extraction establishes repository ownership; it does **not** imply production readiness. Build/test verification, persistence adapters, API/runtime composition and full sourcing workflows remain outstanding.

## Domain ownership

- Procurement owns requisitions, sourcing/RFx, supplier offers/evaluation/award, purchase orders and commercial reconciliation.
- Party/Organization owns supplier identity.
- Budget owns budget plans, balances and authorization policy.
- Warehouse owns physical receiving, inspection, putaway, picking and packing execution.
- Inventory owns stock balances and the authoritative stock movement ledger.
- Finance owns supplier invoices, AP liabilities and payment/settlement.
- Logistics owns transportation and delivery execution.

A Warehouse receipt result may drive Procurement's PO reconciliation and Inventory's stock posting through separate contracts. These are not one shared transaction or one shared aggregate.

## Start here

- [AGENTS.md](AGENTS.md) — repository policy and contributor entry point.
- [Module Catalog](docs/MODULE-CATALOG.md) — module inventory and ownership.
- [Architecture](docs/ARCHITECTURE.md) — dependency direction and integration model.
- [Domain Boundaries](docs/DOMAIN-BOUNDARIES.md) — cross-context ownership.
- [Aggregate Audit](docs/AGGREGATE-AUDIT.md) — current requisition, PO and receipt findings.
- [Extraction Status](docs/EXTRACTION-STATUS.md) — what has and has not been verified.
- [Roadmap](docs/ROADMAP.md) — implementation sequence.

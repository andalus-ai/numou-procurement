package tech.kayys.numou.purchasing.spi;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Procurement-owned inbound contract for a completed Warehouse receiving/inspection result.
 *
 * <p>This is an integration DTO, not a Warehouse domain model. A Warehouse adapter maps its
 * versioned receipt-result event into this contract. The source event ID is the idempotency
 * key passed to Procurement; adapters must preserve it across redelivery.</p>
 */
public record WarehouseReceiptResult(
        String eventId,
        int schemaVersion,
        String tenantId,
        String ledgerId,
        String correlationId,
        Instant occurredAt,
        String warehouseWorkOrderId,
        String warehouseReceiptId,
        String purchaseOrderId,
        String purchaseOrderLineId,
        String itemReference,
        String unitOfMeasure,
        BigDecimal acceptedQuantity,
        BigDecimal rejectedQuantity,
        String inspectorId) {

    public static final String EVENT_TYPE = "warehouse.receipt-inspection-completed.v1";
    public static final int SUPPORTED_SCHEMA_VERSION = 1;

    public WarehouseReceiptResult {
        eventId = required(eventId, "eventId");
        tenantId = required(tenantId, "tenantId");
        ledgerId = required(ledgerId, "ledgerId");
        correlationId = required(correlationId, "correlationId");
        Objects.requireNonNull(occurredAt, "occurredAt is required");
        warehouseWorkOrderId = required(warehouseWorkOrderId, "warehouseWorkOrderId");
        warehouseReceiptId = required(warehouseReceiptId, "warehouseReceiptId");
        purchaseOrderId = required(purchaseOrderId, "purchaseOrderId");
        purchaseOrderLineId = required(purchaseOrderLineId, "purchaseOrderLineId");
        itemReference = required(itemReference, "itemReference");
        unitOfMeasure = required(unitOfMeasure, "unitOfMeasure");
        Objects.requireNonNull(acceptedQuantity, "acceptedQuantity is required");
        Objects.requireNonNull(rejectedQuantity, "rejectedQuantity is required");
        inspectorId = required(inspectorId, "inspectorId");
        if (schemaVersion != SUPPORTED_SCHEMA_VERSION) {
            throw new IllegalArgumentException("Unsupported warehouse receipt result schema version: " + schemaVersion);
        }
        if (acceptedQuantity.signum() < 0 || rejectedQuantity.signum() < 0
                || acceptedQuantity.add(rejectedQuantity).signum() <= 0) {
            throw new IllegalArgumentException("Accepted/rejected quantities must be non-negative and total positive");
        }
    }

    private static String required(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " is required");
        return value.trim();
    }
}

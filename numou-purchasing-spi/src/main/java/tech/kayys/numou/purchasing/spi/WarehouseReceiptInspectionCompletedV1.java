package tech.kayys.numou.purchasing.spi;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/** Transport-neutral representation of Warehouse's receipt-inspection-completed.v1 payload. */
public record WarehouseReceiptInspectionCompletedV1(
        String eventId, String eventType, int schemaVersion, String tenantId, String correlationId,
        Instant occurredAt, String warehouseWorkOrderId, String warehouseLineId, String warehouseReceiptId,
        String purchaseOrderId, String purchaseOrderLineId, String itemReference, String unitOfMeasure,
        BigDecimal acceptedQuantity, BigDecimal rejectedQuantity, String inspectorId) {
    public static final String EVENT_TYPE = "warehouse.receipt-inspection-completed.v1";
    public static final int SCHEMA_VERSION = 1;

    public WarehouseReceiptInspectionCompletedV1 {
        eventId = required(eventId, "eventId");
        if (!EVENT_TYPE.equals(eventType)) throw new IllegalArgumentException("Unsupported Warehouse event type");
        if (schemaVersion != SCHEMA_VERSION) throw new IllegalArgumentException("Unsupported Warehouse event schema version");
        tenantId = required(tenantId, "tenantId");
        correlationId = required(correlationId, "correlationId");
        Objects.requireNonNull(occurredAt, "occurredAt is required");
        warehouseWorkOrderId = required(warehouseWorkOrderId, "warehouseWorkOrderId");
        warehouseLineId = required(warehouseLineId, "warehouseLineId");
        warehouseReceiptId = required(warehouseReceiptId, "warehouseReceiptId");
        purchaseOrderId = required(purchaseOrderId, "purchaseOrderId");
        purchaseOrderLineId = required(purchaseOrderLineId, "purchaseOrderLineId");
        itemReference = required(itemReference, "itemReference");
        unitOfMeasure = required(unitOfMeasure, "unitOfMeasure");
        Objects.requireNonNull(acceptedQuantity, "acceptedQuantity is required");
        Objects.requireNonNull(rejectedQuantity, "rejectedQuantity is required");
        inspectorId = required(inspectorId, "inspectorId");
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

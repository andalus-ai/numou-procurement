package tech.kayys.numou.purchasing.domain.event.procurement;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record PurchaseOrderReceiptReconciled(
        UUID eventId, Instant occurredAt, String tenantId, String ledgerId,
        String correlationId, String causationId, String purchaseOrderId,
        String purchaseOrderLineId, BigDecimal reconciledQuantity
) implements ProcurementDomainEvent {
    public PurchaseOrderReceiptReconciled {
        Objects.requireNonNull(eventId, "eventId is required");
        Objects.requireNonNull(occurredAt, "occurredAt is required");
        require(tenantId, "tenantId");
        require(ledgerId, "ledgerId");
        require(purchaseOrderId, "purchaseOrderId");
        require(purchaseOrderLineId, "purchaseOrderLineId");
        Objects.requireNonNull(reconciledQuantity, "reconciledQuantity is required");
        if (reconciledQuantity.signum() <= 0) throw new IllegalArgumentException("reconciledQuantity must be positive");
    }

    public static PurchaseOrderReceiptReconciled of(String tenantId, String ledgerId,
            String purchaseOrderId, String purchaseOrderLineId, BigDecimal quantity, String correlationId) {
        return new PurchaseOrderReceiptReconciled(UUID.randomUUID(), Instant.now(), tenantId,
                ledgerId, correlationId, null, purchaseOrderId, purchaseOrderLineId, quantity);
    }

    @Override
    public String eventType() { return "procurement.purchase-order.receipt-reconciled"; }

    private static void require(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " is required");
    }
}

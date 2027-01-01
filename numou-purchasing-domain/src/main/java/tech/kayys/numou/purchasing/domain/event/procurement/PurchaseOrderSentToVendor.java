package tech.kayys.numou.purchasing.domain.event.procurement;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record PurchaseOrderSentToVendor(
        UUID eventId, Instant occurredAt, String tenantId, String ledgerId,
        String correlationId, String causationId, String purchaseOrderId, String supplierPartyId
) implements ProcurementDomainEvent {
    public PurchaseOrderSentToVendor {
        Objects.requireNonNull(eventId, "eventId is required");
        Objects.requireNonNull(occurredAt, "occurredAt is required");
        require(tenantId, "tenantId");
        require(ledgerId, "ledgerId");
        require(purchaseOrderId, "purchaseOrderId");
        require(supplierPartyId, "supplierPartyId");
    }

    public static PurchaseOrderSentToVendor of(String tenantId, String ledgerId,
            String purchaseOrderId, String supplierPartyId, String correlationId) {
        return new PurchaseOrderSentToVendor(UUID.randomUUID(), Instant.now(), tenantId,
                ledgerId, correlationId, null, purchaseOrderId, supplierPartyId);
    }

    @Override
    public String eventType() { return "procurement.purchase-order.sent-to-supplier"; }

    private static void require(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " is required");
    }
}

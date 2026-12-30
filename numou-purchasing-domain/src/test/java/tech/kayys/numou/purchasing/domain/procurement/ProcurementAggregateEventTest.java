package tech.kayys.numou.purchasing.domain.procurement;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.foundation.domain.event.DomainEvent;
import tech.kayys.numou.foundation.domain.valueobject.Money;
import tech.kayys.numou.purchasing.domain.event.procurement.ProcurementDomainEvent;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProcurementAggregateEventTest {

    @Test
    void purchaseOrderEmitsTypedVersionedEventsForSupplierLifecycle() {
        PurchaseOrder order = PurchaseOrder.create("PO-1", "tenant-a", "ledger-a", "party-supplier-1");
        order.addLine(PoLine.of("LINE-1", "SKU-1", "Item", BigDecimal.ONE,
                Money.of(new BigDecimal("100"), "IDR")));
        order.approve("buyer-1");
        order.sendToVendor();
        order.recordReceipt("LINE-1", BigDecimal.ONE);

        List<DomainEvent> events = order.pullDomainEvents();

        assertEquals(4, events.size());
        assertEquals(List.of(
                "purchasing.purchase-order.created",
                "purchasing.purchase-order.approved",
                "procurement.purchase-order.sent-to-supplier",
                "procurement.purchase-order.receipt-reconciled"
        ), events.stream().map(DomainEvent::eventType).toList());
        assertTrue(events.stream().allMatch(ProcurementDomainEvent.class::isInstance));
        assertTrue(events.stream().map(ProcurementDomainEvent.class::cast)
                .allMatch(event -> event.schemaVersion() == 1));
        assertTrue(order.pullDomainEvents().isEmpty());
    }

    @Test
    void requisitionEmitsTypedEventsAndDrainsOnlyWhenPulled() {
        PurchaseRequisition requisition = PurchaseRequisition.create(
                "REQ-1", "tenant-a", "ledger-a", "department-a");
        requisition.addLine(new RequisitionLine("LINE-1", "Item", BigDecimal.ONE,
                Money.of(new BigDecimal("100"), "IDR")));
        requisition.submit();
        requisition.approve("manager-1");

        List<DomainEvent> events = requisition.pullDomainEvents();

        assertEquals(3, events.size());
        assertEquals(List.of(
                "purchasing.requisition.created",
                "purchasing.requisition.submitted",
                "purchasing.requisition.approved"
        ), events.stream().map(DomainEvent::eventType).toList());
        assertTrue(events.stream().allMatch(ProcurementDomainEvent.class::isInstance));
        assertTrue(events.stream().map(ProcurementDomainEvent.class::cast)
                .allMatch(event -> event.schemaVersion() == 1));
        assertTrue(requisition.pullDomainEvents().isEmpty());
    }

    @Test
    void aggregatesRejectDuplicateLineIdentifiers() {
        PurchaseOrder order = PurchaseOrder.create("PO-2", "tenant-a", "ledger-a", "party-supplier-1");
        PoLine poLine = PoLine.of("LINE-1", "SKU-1", "Item", BigDecimal.ONE,
                Money.of(new BigDecimal("100"), "IDR"));
        order.addLine(poLine);
        assertThrows(IllegalArgumentException.class, () -> order.addLine(poLine));

        PurchaseRequisition requisition = PurchaseRequisition.create(
                "REQ-2", "tenant-a", "ledger-a", "department-a");
        RequisitionLine reqLine = new RequisitionLine("LINE-1", "Item", BigDecimal.ONE,
                Money.of(new BigDecimal("100"), "IDR"));
        requisition.addLine(reqLine);
        assertThrows(IllegalArgumentException.class, () -> requisition.addLine(reqLine));
    }
}

package tech.kayys.numou.purchasing.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tech.kayys.numou.foundation.domain.valueobject.Money;
import tech.kayys.numou.purchasing.domain.procurement.GoodsReceipt;
import tech.kayys.numou.purchasing.domain.procurement.PoLine;
import tech.kayys.numou.purchasing.domain.procurement.PurchaseOrder;
import tech.kayys.numou.purchasing.spi.GoodsReceiptRepository;
import tech.kayys.numou.purchasing.spi.PurchaseOrderRepository;
import tech.kayys.numou.purchasing.spi.PurchasingUnitOfWork;
import tech.kayys.numou.purchasing.spi.WarehouseReceiptResult;
import tech.kayys.numou.purchasing.spi.WarehouseReceiptInspectionCompletedV1;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PurchaseOrderServiceTest {
    private final Map<String, PurchaseOrder> orders = new HashMap<>();
    private final Map<String, GoodsReceipt> receipts = new HashMap<>();
    private PurchaseOrderService service;

    @BeforeEach
    void setUp() {
        PurchaseOrderRepository orderRepository = new PurchaseOrderRepository() {
            @Override public Optional<PurchaseOrder> findByTenantAndId(String tenantId, String id) {
                PurchaseOrder value = orders.get(tenantId + ":" + id);
                return Optional.ofNullable(value);
            }
            @Override public void save(PurchaseOrder order) {
                orders.put(order.tenantId() + ":" + order.poId(), order);
            }
        };
        GoodsReceiptRepository receiptRepository = new GoodsReceiptRepository() {
            @Override public Optional<GoodsReceipt> findByTenantAndId(String tenantId, String id) {
                return Optional.ofNullable(receipts.get(tenantId + ":" + id));
            }
            @Override public void save(GoodsReceipt receipt) {
                String key = receipt.tenantId() + ":" + receipt.receiptId();
                if (receipts.putIfAbsent(key, receipt) != null) {
                    throw new IllegalStateException("Duplicate receipt");
                }
            }
        };
        PurchasingUnitOfWork unitOfWork = Runnable::run;
        service = new PurchaseOrderService(orderRepository, receiptRepository, unitOfWork);

        service.createDraft("tenant-a", "PO-1", "ledger-a", "supplier-a");
        service.addLine("tenant-a", "PO-1", PoLine.of("LINE-1", "FILTER-01", "Oil filter",
                new BigDecimal("5"), Money.of(new BigDecimal("25000"), "IDR")));
        service.approve("tenant-a", "PO-1", "buyer-1");
        service.sendToVendor("tenant-a", "PO-1");
    }

    @Test
    void receiptIsIdempotentAndPartialReceiptKeepsRemainingQuantity() {
        GoodsReceipt first = service.receive("tenant-a", "GR-1", "ledger-a", "PO-1",
                "LINE-1", new BigDecimal("2"), "receiver-1");
        GoodsReceipt replay = service.receive("tenant-a", "GR-1", "ledger-a", "PO-1",
                "LINE-1", new BigDecimal("2.0"), "receiver-1");

        assertEquals(first.receiptId(), replay.receiptId());
        assertEquals(1, receipts.size());
        assertEquals(0, service.findOrder("tenant-a", "PO-1").lines().getFirst()
                .receivedQuantity().compareTo(new BigDecimal("2")));
    }

    @Test
    void receiptIdCannotBeReusedWithDifferentQuantity() {
        service.receive("tenant-a", "GR-1", "ledger-a", "PO-1",
                "LINE-1", new BigDecimal("2"), "receiver-1");

        assertThrows(IllegalArgumentException.class, () -> service.receive("tenant-a", "GR-1", "ledger-a", "PO-1",
                "LINE-1", new BigDecimal("3"), "receiver-1"));
        assertEquals(0, service.findOrder("tenant-a", "PO-1").lines().getFirst()
                .receivedQuantity().compareTo(new BigDecimal("2")));
    }

    @Test
    void warehouseReceiptResultReconcilesOnlyAcceptedQuantity() {
        WarehouseReceiptResult result = new WarehouseReceiptResult(
                "warehouse-event-1", 1, "tenant-a", "ledger-a", "corr-1", Instant.parse("2026-12-31T00:00:00Z"),
                "WORK-1", "WH-GR-1", "PO-1", "LINE-1", "FILTER-01", "EA",
                new BigDecimal("3"), new BigDecimal("1"), "inspector-1");
        GoodsReceipt receipt = service.reconcileWarehouseReceipt(result).orElseThrow();
        assertEquals("WH-GR-1", receipt.receiptId());
        assertEquals(new BigDecimal("3"), receipt.quantityReceived());
        assertEquals(0, service.findOrder("tenant-a", "PO-1").lines().getFirst().receivedQuantity().compareTo(new BigDecimal("3")));
    }

    @Test
    void warehouseReceiptWithNoAcceptedQuantityDoesNotAdvancePurchaseOrder() {
        WarehouseReceiptResult result = new WarehouseReceiptResult(
                "warehouse-event-rejected", 1, "tenant-a", "ledger-a", "corr-2", Instant.parse("2026-12-31T00:00:00Z"),
                "WORK-2", "WH-GR-2", "PO-1", "LINE-1", "FILTER-01", "EA",
                BigDecimal.ZERO, new BigDecimal("2"), "inspector-1");
        assertTrue(service.reconcileWarehouseReceipt(result).isEmpty());
        assertEquals(0, service.findOrder("tenant-a", "PO-1").lines().getFirst().receivedQuantity().compareTo(BigDecimal.ZERO));
        assertTrue(receipts.isEmpty());
    }

    @Test
    void warehouseReceiptRejectsMismatchedItemAndUnsupportedSchema() {
        WarehouseReceiptResult mismatchedItem = new WarehouseReceiptResult(
                "warehouse-event-2", 1, "tenant-a", "ledger-a", "corr-3", Instant.parse("2026-12-31T00:00:00Z"),
                "WORK-3", "WH-GR-3", "PO-1", "LINE-1", "OTHER-SKU", "EA",
                BigDecimal.ONE, BigDecimal.ZERO, "inspector-1");
        assertThrows(IllegalArgumentException.class, () -> service.reconcileWarehouseReceipt(mismatchedItem));
        assertThrows(IllegalArgumentException.class, () -> new WarehouseReceiptResult(
                "warehouse-event-3", 2, "tenant-a", "ledger-a", "corr-4", Instant.parse("2026-12-31T00:00:00Z"),
                "WORK-4", "WH-GR-4", "PO-1", "LINE-1", "FILTER-01", "EA",
                BigDecimal.ONE, BigDecimal.ZERO, "inspector-1"));
    }

    @Test
    void warehouseV1EventResolvesLedgerFromPurchaseOrderAndUsesWarehouseReceiptIdentity() {
        WarehouseReceiptInspectionCompletedV1 event = new WarehouseReceiptInspectionCompletedV1(
                "warehouse-event-v1", WarehouseReceiptInspectionCompletedV1.EVENT_TYPE, 1,
                "tenant-a", "corr-v1", Instant.parse("2026-12-31T00:00:00Z"),
                "WORK-10", "WORK-LINE-10", "WH-GR-10", "PO-1", "LINE-1",
                "FILTER-01", "EA", new BigDecimal("2"), new BigDecimal("1"), "inspector-10");

        GoodsReceipt receipt = service.reconcileWarehouseReceipt(event).orElseThrow();

        assertEquals("WH-GR-10", receipt.receiptId());
        assertEquals("ledger-a", receipt.ledgerId());
        assertEquals(new BigDecimal("2"), receipt.quantityReceived());
    }

    @Test
    void warehouseV1EventWithWrongTenantCannotResolveAnotherTenantsPurchaseOrder() {
        WarehouseReceiptInspectionCompletedV1 event = new WarehouseReceiptInspectionCompletedV1(
                "warehouse-event-tenant", WarehouseReceiptInspectionCompletedV1.EVENT_TYPE, 1,
                "tenant-b", "corr-tenant", Instant.parse("2026-12-31T00:00:00Z"),
                "WORK-12", "WORK-LINE-12", "WH-GR-12", "PO-1", "LINE-1",
                "FILTER-01", "EA", BigDecimal.ONE, BigDecimal.ZERO, "inspector-12");

        assertThrows(IllegalArgumentException.class, () -> service.reconcileWarehouseReceipt(event));
    }

    @Test
    void purchaseOrderLookupIsTenantScoped() {
        assertThrows(IllegalArgumentException.class, () -> service.findOrder("tenant-b", "PO-1"));
    }

    @Test
    void overReceiptIsRejectedWithoutSavingReceipt() {
        assertThrows(IllegalArgumentException.class, () -> service.receive("tenant-a", "GR-OVER", "ledger-a", "PO-1",
                "LINE-1", new BigDecimal("6"), "receiver-1"));
        assertTrue(receipts.isEmpty());
        assertEquals(0, service.findOrder("tenant-a", "PO-1").lines().getFirst()
                .receivedQuantity().compareTo(BigDecimal.ZERO));
    }
}

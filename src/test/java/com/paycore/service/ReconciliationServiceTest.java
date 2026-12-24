package com.paycore.service;

import com.paycore.domain.ReconciliationStatus;
import com.paycore.domain.SettlementRecord;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ReconciliationServiceTest {

    private final ReconciliationService service = new ReconciliationService();

    @Test
    void detectsMatchedRecord() {
        var ledger  = List.of(new SettlementRecord("GW-101", 100000L, 2000L, 98000L, "INR"));
        var gateway = List.of(new SettlementRecord("GW-101", 100000L, 2000L, 98000L, "INR"));

        Map<String, ReconciliationStatus> report = service.reconcile(ledger, gateway);
        assertEquals(ReconciliationStatus.MATCHED, report.get("GW-101"));
    }

    @Test
    void detectsMissingInGateway() {
        var ledger = List.of(new SettlementRecord("GW-102", 50000L, 1000L, 49000L, "INR"));

        Map<String, ReconciliationStatus> report = service.reconcile(ledger, List.of());
        assertEquals(ReconciliationStatus.MISSING_IN_GATEWAY, report.get("GW-102"));
    }

    @Test
    void detectsMissingInLedger() {
        var gateway = List.of(new SettlementRecord("GW-103", 40000L, 800L, 39200L, "INR"));

        Map<String, ReconciliationStatus> report = service.reconcile(List.of(), gateway);
        assertEquals(ReconciliationStatus.MISSING_IN_LEDGER, report.get("GW-103"));
    }

    @Test
    void detectsAmountAndCurrencyMismatch() {
        var ledger = List.of(
                new SettlementRecord("GW-104", 80000L, 1500L, 78500L, "INR"),
                new SettlementRecord("GW-107", 50000L, 0L, 50000L, "INR")
        );
        var gateway = List.of(
                new SettlementRecord("GW-104", 75000L, 1500L, 73500L, "INR"),
                new SettlementRecord("GW-107", 50000L, 0L, 50000L, "USD")
        );

        Map<String, ReconciliationStatus> report = service.reconcile(ledger, gateway);
        assertEquals(ReconciliationStatus.AMOUNT_MISMATCH, report.get("GW-104"));
        assertEquals(ReconciliationStatus.AMOUNT_MISMATCH, report.get("GW-107"));
    }

    @Test
    void detectsDuplicateInGateway() {
        var ledger  = List.of(new SettlementRecord("GW-105", 30000L, 600L, 29400L, "INR"));
        var gateway = List.of(
                new SettlementRecord("GW-105", 30000L, 600L, 29400L, "INR"),
                new SettlementRecord("GW-105", 30000L, 600L, 29400L, "INR")
        );

        Map<String, ReconciliationStatus> report = service.reconcile(ledger, gateway);
        assertEquals(ReconciliationStatus.DUPLICATE_IN_GATEWAY, report.get("GW-105"));
    }

    @Test
    void detectsFeeMismatch() {
        var ledger  = List.of(new SettlementRecord("GW-106", 60000L, 1200L, 58800L, "INR"));
        var gateway = List.of(new SettlementRecord("GW-106", 60000L, 1200L, 55000L, "INR"));

        Map<String, ReconciliationStatus> report = service.reconcile(ledger, gateway);
        assertEquals(ReconciliationStatus.FEE_MISMATCH, report.get("GW-106"));
    }
}
package com.paycore.service;

import com.paycore.domain.ReconciliationStatus;
import com.paycore.domain.SettlementRecord;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReconciliationService {

    public Map<String, ReconciliationStatus> reconcile(
            List<SettlementRecord> ledgerRecords,
            List<SettlementRecord> gatewayRecords
    ) {
        if (ledgerRecords == null || gatewayRecords == null) {
            throw new IllegalArgumentException("Records lists cannot be null");
        }

        // Keep a List per ref so duplicate gateway rows are NEVER overwritten
        Map<String, List<SettlementRecord>> gwByRef = new HashMap<>();
        for (SettlementRecord gw : gatewayRecords) {
            gwByRef.computeIfAbsent(gw.providerRef(), k -> new ArrayList<>()).add(gw);
        }

        Map<String, ReconciliationStatus> report = new HashMap<>();

        // 1. Check every internal ledger record against the gateway map
        for (SettlementRecord ledger : ledgerRecords) {
            String ref = ledger.providerRef();
            List<SettlementRecord> matches = gwByRef.remove(ref);

            if (matches == null || matches.isEmpty()) {
                report.put(ref, ReconciliationStatus.MISSING_IN_GATEWAY);
            } else if (matches.size() > 1) {
                report.put(ref, ReconciliationStatus.DUPLICATE_IN_GATEWAY);
            } else {
                SettlementRecord gw = matches.get(0);
                if (!ledger.currency().equals(gw.currency())
                        || ledger.grossPaise() != gw.grossPaise()) {
                    report.put(ref, ReconciliationStatus.AMOUNT_MISMATCH);
                } else if (gw.grossPaise() - gw.feePaise() != gw.netPaise()) {
                    report.put(ref, ReconciliationStatus.FEE_MISMATCH);
                } else {
                    report.put(ref, ReconciliationStatus.MATCHED);
                }
            }
        }

        // 2. Remaining gateway refs exist at the bank but NOT in our ledger
        for (String ref : gwByRef.keySet()) {
            report.put(ref, ReconciliationStatus.MISSING_IN_LEDGER);
        }

        return report;
    }
}
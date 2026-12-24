package com.paycore.domain;

public enum ReconciliationStatus {
    MATCHED,
    MISSING_IN_GATEWAY,
    MISSING_IN_LEDGER,
    AMOUNT_MISMATCH,
    FEE_MISMATCH,
    DUPLICATE_IN_GATEWAY
}
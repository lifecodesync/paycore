package com.paycore.domain;

public record SettlementRecord(
        String providerRef,
        long grossPaise,
        long feePaise,
        long netPaise,
        String currency
) {
    public SettlementRecord {
        if (providerRef == null || providerRef.isBlank()) {
            throw new IllegalArgumentException("Provider ref cannot be blank");
        }
        if (grossPaise <= 0 || feePaise < 0 || netPaise < 0) {
            throw new IllegalArgumentException("Amounts cannot be invalid");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency cannot be blank");
        }
    }
}
package com.paycore.api;

public record TransferRequest(long fromAccountId, long toAccountId, long amountPaise, String currency) {
}
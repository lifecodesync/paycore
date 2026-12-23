package com.paycore.service;

import com.paycore.domain.Money;
import com.paycore.domain.PaymentStatus;

public class PaymentService {
    private final PaymentGateway gateway;

    public PaymentService(PaymentGateway gateway) {
        if (gateway == null) {
            throw new IllegalArgumentException("Gateway cannot be null");
        }
        this.gateway = gateway;
    }

    public PaymentStatus authorize(PaymentStatus currentStatus, Money amount) {
        if (currentStatus == null || amount == null) {
            throw new IllegalArgumentException("Status and amount cannot be null");
        }
        if (!currentStatus.canTransitionTo(PaymentStatus.AUTHORIZED)) {
            throw new IllegalArgumentException("Cannot authorize from status: " + currentStatus);
        }

        boolean ok = gateway.charge(amount);
        if (ok) {
            return PaymentStatus.AUTHORIZED;
        }
        return PaymentStatus.FAILED;
    }
}
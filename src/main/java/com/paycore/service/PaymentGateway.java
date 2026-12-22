package com.paycore.service;

import com.paycore.domain.Money;

public interface PaymentGateway {
    boolean charge(Money amount);
}
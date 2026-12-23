package com.paycore.service;

import com.paycore.domain.Money;
import com.paycore.domain.PaymentStatus;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentServiceTest {

    @Test
    void authorizesValidCreatedPayment() {
        PaymentService service = new PaymentService(new UpiGateway());
        PaymentStatus result = service.authorize(PaymentStatus.CREATED, new Money(50000L, "INR"));
        assertEquals(PaymentStatus.AUTHORIZED, result);
    }

    @Test
    void returnsFailedWhenGatewayDeclines() {
        PaymentService service = new PaymentService(new UpiGateway());
        
        PaymentStatus result = service.authorize(PaymentStatus.CREATED, new Money(10000001L, "INR"));
        assertEquals(PaymentStatus.FAILED, result);
    }

    @Test
    void rejectsAuthorizeFromTerminalState() {
        PaymentService service = new PaymentService(new UpiGateway());
        
        assertThrows(IllegalArgumentException.class,
                () -> service.authorize(PaymentStatus.FAILED, new Money(50000L, "INR")));
    }
}
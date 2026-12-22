package com.paycore.service;
import com.paycore.domain.Money;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
class CardGatewayTest{
    PaymentGateway gateway = new CardGateway();

    @Test
    void chargesInrWithinLimit(){
        assertTrue(gateway.charge(new Money(500000L, "INR")));
    }
    @Test
    void chargesUsdWithinLimit(){
        assertTrue(gateway.charge(new Money(10000L, "USD")));
    }
    @Test
    void rejectsAmountAboveCardLimit(){
        assertFalse(gateway.charge(new Money(50000001L, "INR")));
    }
    @Test
    void rejectsUnsupportedCurrency(){
        assertThrows(IllegalArgumentException.class, () -> gateway.charge(new Money(5000L, "EUR")));
    }
}
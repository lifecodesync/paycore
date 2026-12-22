package com.paycore.service;
import com.paycore.domain.Money;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
class UpiGatewayTest{
    PaymentGateway gateway = new UpiGateway();
    @Test
    void chargesAmountWithinUpiLimit(){
        assertTrue(gateway.charge(new Money(50000L, "INR")));
    }
    @Test
    void rejectsAmountAboveUpiLimit(){
        assertFalse(gateway.charge(new Money(10000001L, "INR")));
    }
    @Test
    void rejectsNullAmount(){
        assertThrows(IllegalArgumentException.class, () -> gateway.charge(null));
    }
}
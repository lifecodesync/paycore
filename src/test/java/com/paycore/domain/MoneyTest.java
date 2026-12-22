package com.paycore.domain;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
class MoneyTest{
    @Test
    void addsSameCurrencyWithoutMutatingOriginal(){
        Money a = new Money(50000L, "INR");
        Money b = new Money(25050L, "INR");
        Money total = a.add(b);
        assertEquals(75050L, total.getPaise());
        assertEquals(50000L, a.getPaise());
    }
    @Test
    void rejectsCurrencyMismatch(){
        Money inr = new Money(50000L, "INR");
        Money usd = new Money(1000L, "USD");
        assertThrows(IllegalArgumentException.class, () -> inr.add(usd));
    }
}
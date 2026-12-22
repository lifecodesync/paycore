package com.paycore.domain;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
class WalletTest{
    @Test
    void depositIncreasesBalance(){
        Wallet w = new Wallet(new Money(100000L, "INR"));
        w.deposit(new Money(50000L, "INR"));
        assertEquals(150000L, w.getBalance().getPaise());
    }
    @Test
    void withdrawDecreasesBalance(){
        Wallet w = new Wallet(new Money(100000L, "INR"));
        w.withdraw(new Money(40000L, "INR"));
        assertEquals(60000L, w.getBalance().getPaise());
    }
    @Test
    void rejectsOverdraftWithdraw(){
        Wallet w = new Wallet(new Money(10000L, "INR"));
        assertThrows(IllegalArgumentException.class, () -> w.withdraw(new Money(200000L, "INR")));
    }

}
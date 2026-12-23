package com.paycore.domain;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WalletConcurrencyTest {

    @Test
    void concurrentDepositsNeverLoseMoney() throws InterruptedException {
        Wallet wallet = new Wallet(new Money(0L, "INR"));
        int threadCount = 50;
        int depositsPerThread = 1000;
        Money depositAmount = new Money(100L, "INR"); // ₹1.00

        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < depositsPerThread; j++) {
                    wallet.deposit(depositAmount);
                }
            });
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            t.join(); 
        }

        long expected = 50L * 1000L * 100L;
        assertEquals(expected, wallet.getBalance().getPaise());
    }
}
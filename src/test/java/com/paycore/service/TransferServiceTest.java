package com.paycore.service;

import com.paycore.domain.Money;
import com.paycore.domain.Wallet;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferServiceTest {

    @Test
    void transfersMoneyAndConservesTotal() {
        Wallet a = new Wallet(new Money(100000L, "INR"));
        Wallet b = new Wallet(new Money(100000L, "INR"));
        TransferService service = new TransferService();

        service.transfer(1L, a, 2L, b, new Money(30000L, "INR"));

        assertEquals(70000L, a.getBalance().getPaise());
        assertEquals(130000L, b.getBalance().getPaise());
    }

    @Test
    void concurrentOppositeTransfersNeverDeadlock() throws InterruptedException {
        Wallet a = new Wallet(new Money(100000L, "INR"));
        Wallet b = new Wallet(new Money(100000L, "INR"));
        TransferService service = new TransferService();
        Money step = new Money(100L, "INR");

        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            final boolean aToB = (i % 2 == 0);
            Thread t = new Thread(() -> {
                if (aToB) {
                    service.transfer(1L, a, 2L, b, step);
                } else {
                    service.transfer(2L, b, 1L, a, step);
                }
            });
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        long total = a.getBalance().getPaise() + b.getBalance().getPaise();
        assertEquals(200000L, total);
    }
}
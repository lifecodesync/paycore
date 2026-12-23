package com.paycore.service;

import com.paycore.domain.Money;
import com.paycore.domain.Wallet;

public class TransferService {

    public void transfer(long fromId, Wallet from, long toId, Wallet to, Money amount) {
        if (from == null || to == null || amount == null) {
            throw new IllegalArgumentException("Wallets and amount cannot be null");
        }
        if (fromId == toId) {
            throw new IllegalArgumentException("Cannot transfer to the same wallet");
        }

        Wallet first  = (fromId < toId) ? from : to;
        Wallet second = (fromId < toId) ? to   : from;

        synchronized (first) {
            synchronized (second) {
                from.withdraw(amount);
                to.deposit(amount);
            }
        }
    }
}
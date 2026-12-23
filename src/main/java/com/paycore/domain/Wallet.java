package com.paycore.domain;
public class Wallet{
    private Money balance;
    public Wallet(Money initialBalance){
        if(initialBalance == null){
            throw new IllegalArgumentException("REJECTED");
        }
        this.balance = initialBalance;
    }
    public synchronized Money getBalance(){
        return balance;
    }
    public synchronized void deposit(Money amount){
        this.balance = this.balance.add(amount);
    }
    public synchronized void withdraw(Money amount){
        this.balance = this.balance.subtract(amount);
    }
}
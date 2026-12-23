package com.paycore.domain;
class Wallet{
    private Money balance;
    Wallet(Money initialBalance){
        if(initialBalance == null){
            throw new IllegalArgumentException("REJECTED");
        }
        this.balance = initialBalance;
    }
    synchronized Money getBalance(){
        return balance;
    }
    synchronized void deposit(Money amount){
        this.balance = this.balance.add(amount);
    }
    synchronized void withdraw(Money amount){
        this.balance = this.balance.subtract(amount);
    }
}
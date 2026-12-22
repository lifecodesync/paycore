package com.paycore.domain;
class Wallet{
    private Money balance;
    Wallet(Money initialBalance){
        if(initialBalance == null){
            throw new IllegalArgumentException("REJECTED");
        }
        this.balance = initialBalance;
    }
    Money getBalance(){
        return balance;
    }
    void deposit(Money amount){
        this.balance = this.balance.add(amount);
    }
    void withdraw(Money amount){
        this.balance = this.balance.subtract(amount);
    }
}
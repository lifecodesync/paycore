package com.paycore.service;                        

import com.paycore.domain.Money;                      

public class CardGateway implements PaymentGateway{
    @Override
    public boolean charge(Money amount){
        if(amount == null){
            throw new IllegalArgumentException("Amount cannot be null");
        }
        String currency = amount.getCurrency();
        if(!"INR".equals(currency) && !"USD".equals(currency)){
            throw new IllegalArgumentException("Currency must be INR or USD");
        }
        return amount.getPaise() <= 50000000L;  
    }
}
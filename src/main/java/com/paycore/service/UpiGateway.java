package com.paycore.service;                        

import com.paycore.domain.Money;                      

public class UpiGateway implements PaymentGateway {   

    @Override                                         
    public boolean charge(Money amount) {             
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        return amount.getPaise() <= 10000000L;        
    }
}
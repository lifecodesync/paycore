package com.paycore.domain;
public class Money{
    private final long paise;
    private final String currency;
    public Money(long paise, String currency){
        if(paise < 0 || currency == null || currency.isBlank()){
            throw new IllegalArgumentException("Paise cannot be negative");
        }
        this.paise = paise;
        this.currency = currency;
    }
    public long getPaise(){
        return paise;
    }
    public String getCurrency(){
        return currency;
    }
    Money add(Money other){
        if (other == null){
            throw new IllegalArgumentException("Other money cannot be null");
        }
        if (!this.currency.equals(other.currency)){
            throw new IllegalArgumentException("Currency Mismatch");
        }
        
        long total = Math.addExact(this.paise, other.paise);
        return new Money(total, this.currency);
    }
    Money subtract(Money other){
        if (other == null){
            throw new IllegalArgumentException("Other money cannot be null");
        }
        if (!this.currency.equals(other.currency)){
            throw new IllegalArgumentException("Currency Mismatch");
        }
        if(other.paise > this.paise){
          throw new IllegalArgumentException("Other cant be greater than this");
        }
        long total = Math.subtractExact(this.paise, other.paise);
        return new Money(total, this.currency);

    }
    public static void main(String[] args){
        Money a = new Money(50000L , "INR");
        Money b = new Money(25050L, "INR");
        Money c = a.add(b);
        Money d = a.subtract(b);
        System.out.println("a = "+a.getPaise());
        System.out.println("c = "+c.getPaise());
        System.out.println("d = "+d.getPaise());
    }
}  
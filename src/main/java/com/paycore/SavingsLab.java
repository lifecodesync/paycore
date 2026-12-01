package com.paycore;

public class SavingsLab {
    public static void main(String[] args) {
        long limit = 3000000000L;
        long total = 0L;
        long deposit = 1000L;

        for (int month = 1; month <= 4; month++) {
            total += deposit;
            System.out.println("Month " + month + ": " + total);
        }
    }
}
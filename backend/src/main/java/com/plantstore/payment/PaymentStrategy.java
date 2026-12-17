package com.plantstore.payment;

public interface PaymentStrategy {
    boolean pay(String cardNumber);
}

package com.plantstore.payment;

import org.springframework.stereotype.Component;

@Component
public class CreditPayment implements PaymentStrategy{
    int attempts = 0;

    public boolean pay(String num) {
        attempts++;
        return attempts % 3 != 0;   // every 3rd attempt is declined across everyone
    }
}

package com.plantstore.payment;

import org.springframework.stereotype.Component;

@Component
public class DebitPayment implements PaymentStrategy {
    int attempts = 0;

    public boolean pay(String num) {
        attempts++;
        return attempts % 2 != 0;   // every 2nd attempt is declined across everyone
    }
}


package com.tdmu.phonestore.factory;

import com.tdmu.phonestore.domain.PaymentMethod;

public class PaymentFactory {
    public static Payment create(PaymentMethod m) {
        return switch (m) {
            case CASH -> new CashPayment();
            case CARD -> new CardPayment();
        };
    }
}

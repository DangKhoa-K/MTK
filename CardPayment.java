
package com.tdmu.phonestore.factory;

public class CardPayment implements Payment {
    @Override public String pay(double amount) { return "Thanh toán thẻ: " + amount + " VND"; }
    @Override public String methodName() { return "Thẻ"; }
}

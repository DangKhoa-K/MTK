
package com.tdmu.phonestore.factory;

public class CashPayment implements Payment {
    @Override public String pay(double amount) { return "Thanh toán tiền mặt: " + amount + " VND"; }
    @Override public String methodName() { return "Tiền mặt"; }
}

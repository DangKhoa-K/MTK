
package com.tdmu.phonestore.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private final String id;
    private final LocalDateTime createdAt;
    private final List<LineItem> items = new ArrayList<>();
    private double totalBeforeDiscount;
    private double totalAfterDiscount;
    private double discountAmount;
    private String discountLabel;
    private String paymentMethod;

    public Order(String id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<LineItem> getItems() { return items; }
    public void addItem(LineItem li) { items.add(li); }

    public double getTotalBeforeDiscount() { return totalBeforeDiscount; }
    public void setTotalBeforeDiscount(double v) { totalBeforeDiscount = v; }

    public double getTotalAfterDiscount() { return totalAfterDiscount; }
    public void setTotalAfterDiscount(double v) { totalAfterDiscount = v; }
    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double v) { discountAmount = v; }

    public String getDiscountLabel() { return discountLabel; }
    public void setDiscountLabel(String s) { discountLabel = s; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}

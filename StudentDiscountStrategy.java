
package com.tdmu.phonestore.strategy;

import com.tdmu.phonestore.domain.LineItem;
import java.util.List;

public class StudentDiscountStrategy implements PricingStrategy {
    @Override public double total(List<LineItem> items) {
        double sum = items.stream().mapToDouble(LineItem::subTotal).sum();
        return sum * 0.90; // giảm 10%
    }
    @Override public String name() { return "SV -10%"; }
}

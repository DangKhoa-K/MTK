
package com.tdmu.phonestore.strategy;

import com.tdmu.phonestore.domain.LineItem;
import java.util.List;

public class SeasonalDiscountStrategy implements PricingStrategy {
    @Override public double total(List<LineItem> items) {
        double sum = items.stream().mapToDouble(LineItem::subTotal).sum();
        return sum * 0.85; // giảm 15%
    }
    @Override public String name() { return "Mùa vụ -15%"; }
}

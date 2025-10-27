
package com.tdmu.phonestore.strategy;

import com.tdmu.phonestore.domain.LineItem;
import java.util.List;

public class NoDiscountStrategy implements PricingStrategy {
    @Override public double total(List<LineItem> items) {
        return items.stream().mapToDouble(LineItem::subTotal).sum();
    }
    @Override public String name() { return "Không giảm"; }
}

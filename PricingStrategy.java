
package com.tdmu.phonestore.strategy;

import com.tdmu.phonestore.domain.LineItem;
import java.util.List;

public interface PricingStrategy {
    double total(List<LineItem> items); // trả về tổng sau chiết khấu/thuế
    String name();
}

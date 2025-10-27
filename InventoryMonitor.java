
package com.tdmu.phonestore.observer;

import com.tdmu.phonestore.domain.Product;

import java.util.ArrayList;
import java.util.List;

public class InventoryMonitor {
    private final List<InventoryObserver> observers = new ArrayList<>();
    private int threshold = 3;

    public void subscribe(InventoryObserver o) { observers.add(o); }
    public void unsubscribe(InventoryObserver o) { observers.remove(o); }
    public void setThreshold(int t) { threshold = t; }

    public void onStockChanged(Product p) {
        if (p.getStock() < threshold) {
            for (InventoryObserver o : observers) o.lowStock(p);
        }
    }
}

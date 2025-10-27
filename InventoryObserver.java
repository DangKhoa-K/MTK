
package com.tdmu.phonestore.observer;

import com.tdmu.phonestore.domain.Product;

public interface InventoryObserver {
    void lowStock(Product p);
}

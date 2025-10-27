
package com.tdmu.phonestore.observer;

import com.tdmu.phonestore.domain.Product;

public class ConsoleNotifier implements InventoryObserver {
    @Override public void lowStock(Product p) {
        System.out.println("[CẢNH BÁO] Tồn kho thấp: " + p.getId() + " - " + p.getName() + " (còn " + p.getStock() + ")");
    }
}

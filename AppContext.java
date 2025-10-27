package com.tdmu.phonestore.ui;

import com.tdmu.phonestore.observer.ConsoleNotifier;
import com.tdmu.phonestore.observer.InventoryMonitor;
import com.tdmu.phonestore.repository.ProductRepository;
import com.tdmu.phonestore.repository.OrderRepository;
import com.tdmu.phonestore.repository.SqliteProductRepository;
import com.tdmu.phonestore.repository.SqliteOrderRepository;
import com.tdmu.phonestore.service.OrderService;
import com.tdmu.phonestore.service.ProductService;
import com.tdmu.phonestore.strategy.PricingStrategy;

public class AppContext {
    private static final ProductRepository PRODUCT_REPO = new SqliteProductRepository();
    private static final ProductService PRODUCT_SERVICE = new ProductService(PRODUCT_REPO);
    private static final OrderRepository ORDER_REPO = new SqliteOrderRepository();
    private static final InventoryMonitor MONITOR = new InventoryMonitor();

    static {
        MONITOR.subscribe(new ConsoleNotifier());
    }

    public static ProductService productService() { return PRODUCT_SERVICE; }
    public static InventoryMonitor monitor() { return MONITOR; }

    public static OrderService orderService(PricingStrategy strategy) {
        return new OrderService(ORDER_REPO, PRODUCT_REPO, MONITOR, strategy);
    }
}

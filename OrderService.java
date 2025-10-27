
package com.tdmu.phonestore.service;

import com.tdmu.phonestore.domain.*;
import com.tdmu.phonestore.observer.InventoryMonitor;
import com.tdmu.phonestore.repository.OrderRepository;
import com.tdmu.phonestore.repository.ProductRepository;
import com.tdmu.phonestore.strategy.PricingStrategy;

import java.util.List;
import java.util.UUID;

public class OrderService {
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final InventoryMonitor monitor;
    private final PricingStrategy pricing;

    public OrderService(OrderRepository orderRepo, ProductRepository productRepo,
                        InventoryMonitor monitor, PricingStrategy pricing) {
        this.orderRepo = orderRepo;
        this.productRepo = productRepo;
        this.monitor = monitor;
        this.pricing = pricing;
    }

    public Order createOrder(List<LineItem> items, PaymentMethod pm) {
        Order o = new Order(UUID.randomUUID().toString());
        for (LineItem li : items) o.addItem(li);
        double before = items.stream().mapToDouble(LineItem::subTotal).sum();
        double after = pricing.total(items);
        o.setTotalBeforeDiscount(before);
        o.setTotalAfterDiscount(after);
        o.setPaymentMethod(pm.name());
        double discount = Math.max(0, before - after);
        o.setDiscountAmount(discount);
        o.setDiscountLabel(pricing.name());

        // reduce stock
        for (LineItem li : items) {
            Product p = li.getProduct();
            p.setStock(p.getStock() - li.getQuantity());
            productRepo.update(p);
            monitor.onStockChanged(p);
        }

        orderRepo.add(o);
        return o;
    }
}

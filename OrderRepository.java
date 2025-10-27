
package com.tdmu.phonestore.repository;

import com.tdmu.phonestore.domain.Order;
import java.util.*;

public class OrderRepository {
    private final Map<String, Order> map = new LinkedHashMap<>();
    public void add(Order o) { map.put(o.getId(), o); }
    public Optional<Order> findById(String id) { return Optional.ofNullable(map.get(id)); }
    public List<Order> findAll() { return new ArrayList<>(map.values()); }
}

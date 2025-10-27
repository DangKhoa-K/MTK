
package com.tdmu.phonestore.repository;

import com.tdmu.phonestore.domain.Product;
import java.util.*;

public class InMemoryProductRepository implements ProductRepository {
    private final Map<String, Product> map = new LinkedHashMap<>();
    @Override public void add(Product p) { map.put(p.getId(), p); }
    @Override public void update(Product p) { map.put(p.getId(), p); }
    @Override public void delete(String productId) { map.remove(productId); }
    @Override public List<Product> findAll() { return new ArrayList<>(map.values()); }
    @Override public Optional<Product> findById(String id) { return Optional.ofNullable(map.get(id)); }
}

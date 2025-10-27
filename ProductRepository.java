
package com.tdmu.phonestore.repository;

import com.tdmu.phonestore.domain.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    void add(Product p);
    void update(Product p);
    void delete(String productId);
    List<Product> findAll();
    Optional<Product> findById(String productId);
}

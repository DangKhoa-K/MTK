
package com.tdmu.phonestore.service;

import com.tdmu.phonestore.domain.Product;
import com.tdmu.phonestore.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

public class ProductService {
    private final ProductRepository repo;
    public ProductService(ProductRepository repo) { this.repo = repo; }

    public void add(Product p) { repo.add(p); }
    public void update(Product p) { repo.update(p); }
    public void delete(String id) { repo.delete(id); }
    public List<Product> all() { return repo.findAll(); }
    public Optional<Product> byId(String id) { return repo.findById(id); }
}

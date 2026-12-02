package com.example.pactdemo.provider;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ProductRepository {

    private final Map<Long, Product> store = new ConcurrentHashMap<>();

    public ProductRepository() {
        save(new Product(1, "Laptop", 999.99));
        save(new Product(2, "Mouse", 19.90));
    }

    public Optional<Product> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Product> findAll() {
        List<Product> all = new ArrayList<>(store.values());
        all.sort((a, b) -> Long.compare(a.id(), b.id()));
        return all;
    }

    public void save(Product product) {
        store.put(product.id(), product);
    }

    public void delete(long id) {
        store.remove(id);
    }
}

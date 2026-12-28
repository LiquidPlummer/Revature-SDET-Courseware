package com.example.catalog;

import java.sql.SQLException;

public class PriceList {

    private final ProductRepository repository;

    public PriceList(ProductRepository repository) {
        this.repository = repository;
    }

    public int priceOf(String name) throws SQLException {
        return repository.findByName(name)
                .map(Product::price)
                .orElseThrow(() -> new IllegalArgumentException("Unknown product: " + name));
    }
}

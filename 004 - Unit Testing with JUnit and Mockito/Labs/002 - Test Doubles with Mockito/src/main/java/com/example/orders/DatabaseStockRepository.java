package com.example.orders;

public class DatabaseStockRepository implements StockRepository {

    @Override
    public int unitsInStock(String productId) {
        throw new IllegalStateException("No stock database is available here");
    }
}

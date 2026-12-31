package com.example.orders;

public class OrderService {

    private final StockRepository stock;
    private final Notifier notifier;

    public OrderService(StockRepository stock,
        Notifier notifier){
            this.stock = stock;
            this.notifier = notifier;
        }

    public boolean canFulfil(String productId, int quantity) {
        try {
            return stock.unitsInStock(productId) >= quantity;
        } catch (StockUnavailableException e) {
            return false;
        }
    }

    public void checkStockLevel(String productId) {
        if (stock.unitsInStock(productId) < 5) {
            notifier.sendLowStockAlert(productId);
        }
    }
}

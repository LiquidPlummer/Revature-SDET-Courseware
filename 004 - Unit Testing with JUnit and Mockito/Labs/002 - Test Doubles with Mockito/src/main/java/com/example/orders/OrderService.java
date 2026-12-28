package com.example.orders;

public class OrderService {

    private final StockRepository stock = new DatabaseStockRepository();
    private final Notifier notifier = new EmailNotifier();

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

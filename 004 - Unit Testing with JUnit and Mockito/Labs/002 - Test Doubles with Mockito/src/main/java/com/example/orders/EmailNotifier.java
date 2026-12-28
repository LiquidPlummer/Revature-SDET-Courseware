package com.example.orders;

public class EmailNotifier implements Notifier {

    @Override
    public void sendLowStockAlert(String productId) {
        System.out.println("Emailing the warehouse: " + productId + " is low on stock");
    }
}

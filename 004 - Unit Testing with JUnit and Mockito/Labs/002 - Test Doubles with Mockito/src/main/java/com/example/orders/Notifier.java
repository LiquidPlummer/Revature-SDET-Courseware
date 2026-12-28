package com.example.orders;

public interface Notifier {

    void sendLowStockAlert(String productId);
}

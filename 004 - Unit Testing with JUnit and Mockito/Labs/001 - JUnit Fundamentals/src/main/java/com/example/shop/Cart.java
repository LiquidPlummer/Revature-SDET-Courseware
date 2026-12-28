package com.example.shop;

public class Cart {

    private int itemCount;
    private int subtotal;

    public void add(int price, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        itemCount = itemCount + quantity;
        subtotal = subtotal + price * quantity;
    }

    public int itemCount() {
        return itemCount;
    }

    public int subtotal() {
        return subtotal;
    }

    public Receipt checkout() {
        int discount = subtotal * Discount.percentFor(subtotal) / 100;
        return new Receipt(itemCount, subtotal, discount, subtotal - discount);
    }
}

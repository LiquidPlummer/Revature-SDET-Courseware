package com.example.shop;

public record Receipt(int itemCount, int subtotal, int discount, int total) {
}

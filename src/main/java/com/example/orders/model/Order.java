package com.example.orders.model;

public record Order(
        Long id,
        String product,
        int quantity,
        double price,
        String status
) {
}

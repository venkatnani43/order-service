package com.example.orders.controller;

import com.example.orders.model.Order;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final List<Order> orders = List.of(
            new Order(101L, "Laptop", 2, 75000.00, "CONFIRMED"),
            new Order(102L, "Mobile", 1, 25000.00, "SHIPPED"),
            new Order(103L, "Keyboard", 3, 1500.00, "DELIVERED")
    );

    @GetMapping
    public List<Order> getAllOrders() {
        return orders;
    }

    @GetMapping("/{id}")
    public Order getOrderById(@PathVariable Long id) {
        return orders.stream()
                .filter(order -> order.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new OrderNotFoundException(id));
    }
}

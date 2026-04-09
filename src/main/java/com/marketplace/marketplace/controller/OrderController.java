package com.marketplace.marketplace.controller;

import com.marketplace.marketplace.entity.Order;
import com.marketplace.marketplace.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Sepeti onayla ve sipariş oluştur (Checkout)
    @PostMapping("/checkout")
    public ResponseEntity<Order> checkout(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(orderService.checkout(email));
    }

    // Kullanıcının geçmiş siparişlerini listele
    @GetMapping
    public ResponseEntity<List<Order>> getUserOrders(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(orderService.getUserOrders(email));
    }

    // Admin: Sipariş durumunu güncelle → WebSocket ile kullanıcıya yayınlar
    // status: HAZIRLANIYOR | KARGODA | TESLIM_EDILDI
    @PutMapping("/{orderId}/status")
    public ResponseEntity<Order> updateStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, status));
    }
}

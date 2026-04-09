package com.marketplace.marketplace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marketplace.marketplace.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Spring Data JPA bu metodu isminden okur ve otomatik SQL üretir:
    // SELECT * FROM orders WHERE user_id = ?
    List<Order> findByUserId(Long userId);
}

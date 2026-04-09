package com.marketplace.marketplace.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marketplace.marketplace.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}

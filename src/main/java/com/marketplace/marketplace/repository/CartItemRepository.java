package com.marketplace.marketplace.repository;

import com.marketplace.marketplace.entity.Cart;
import com.marketplace.marketplace.entity.CartItem;
import com.marketplace.marketplace.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
}

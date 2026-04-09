package com.marketplace.marketplace.controller;

import com.marketplace.marketplace.dto.CartResponse;
import com.marketplace.marketplace.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Sepete ürün ekle
    @PostMapping("/add")
    public ResponseEntity<CartResponse> addToCart(
            Authentication authentication,
            @RequestParam Long productId,
            @RequestParam Integer quantity
    ) {
        String email = authentication.getName(); // JWT'den gelen kullanıcı e-postası
        return ResponseEntity.ok(cartService.addToCart(email, productId, quantity));
    }

    // Mevcut sepeti görüntüle
    @GetMapping
    public ResponseEntity<CartResponse> getCart(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(cartService.getCart(email));
    }

    // Sepetten ürün çıkar
    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<CartResponse> removeFromCart(
            Authentication authentication,
            @PathVariable Long productId
    ) {
        String email = authentication.getName();
        return ResponseEntity.ok(cartService.removeFromCart(email, productId));
    }
}

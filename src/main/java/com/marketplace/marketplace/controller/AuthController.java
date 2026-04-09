package com.marketplace.marketplace.controller;

import com.marketplace.marketplace.dto.AuthRequest;
import com.marketplace.marketplace.dto.AuthResponse;
import com.marketplace.marketplace.dto.RegisterRequest;
import com.marketplace.marketplace.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController // Burası internetten gelen istekleri (JSON) karşılar
@RequestMapping("/api/auth") // Sitemizdeki adresi (Hatırla SecurityConfig'te buraları herkese açık bırakmıştık)
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register") // Adam http://localhost:8080/api/auth/register'a istek atacak
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login") // Bu da giriş kapımız
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}

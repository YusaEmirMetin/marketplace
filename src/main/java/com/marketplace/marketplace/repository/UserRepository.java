package com.marketplace.marketplace.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marketplace.marketplace.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    
    // Spring Data JPA bu metodu isminden okur ve otomatik SQL üretir:
    // SELECT * FROM users WHERE email = ?
    Optional<User> findByEmail(String email);
}

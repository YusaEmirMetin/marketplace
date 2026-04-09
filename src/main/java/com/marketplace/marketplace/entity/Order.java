package com.marketplace.marketplace.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many-to-One: Birçok sipariş → Bir kullanıcıya ait
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)  // orders tablosuna "user_id" kolonu ekler
    private User user;

    private Double total;

    private String status;  // HAZIRLANIYOR, KARGODA, TESLIM_EDILDI

    private LocalDateTime createdAt;

    @PrePersist  // Veritabanına kaydedilmeden hemen önce otomatik çalışır
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.status = "HAZIRLANIYOR";
    }

    // Getter & Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

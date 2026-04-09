package com.marketplace.marketplace.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.marketplace.marketplace.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Fiyat aralığına göre ürünleri getirir
    List<Product> findByPriceBetween(double minPrice, double maxPrice);
    
    // Kategoriye göre ürünleri getirir
    List<Product> findByCategory(String category);
    
    // Hem kategori hem fiyat aralığına göre (Daha gelişmiş filtreleme)
    List<Product> findByCategoryAndPriceBetween(String category, double minPrice, double maxPrice);
}

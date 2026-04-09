package com.marketplace.marketplace.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.marketplace.marketplace.dto.ProductRequest;
import com.marketplace.marketplace.dto.ProductResponse;
import com.marketplace.marketplace.entity.Product;
import com.marketplace.marketplace.repository.ProductRepository;
import com.marketplace.marketplace.document.ProductDocument;
import com.marketplace.marketplace.repository.ProductElasticRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductElasticRepository productElasticRepository;

    public ProductService(ProductRepository productRepository, ProductElasticRepository productElasticRepository) {
        this.productRepository = productRepository;
        this.productElasticRepository = productElasticRepository;
    }

    // 1- Yeni Ürün Ekleme (Şimdilik Sadece Postgres)
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());

        // Veritabanına kaydet
        product = productRepository.save(product);

        // Arama yapılabilmesi için Elasticsearch'e kopyasını kaydet!
        try {
            ProductDocument doc = new ProductDocument();
            doc.setId(String.valueOf(product.getId()));
            doc.setName(product.getName());
            doc.setDescription(product.getDescription());
            doc.setPrice(product.getPrice());
            doc.setCategory(product.getCategory());
            productElasticRepository.save(doc);
            System.out.println("✅ Elasticsearch'e başarıyla kaydedildi: " + product.getName());
        } catch (Exception e) {
            // ES'e kayıt olmasa bile Postgres'te güvende; sadece logla.
            System.out.println("⚠️ Elasticsearch kayıt HATASI (kritik değil): " + e.getMessage());
        }

        // Kaydedilen veriyi Müşteriye Gösterilecek Kutuya dönüştür
        return mapToResponse(product);
    }

    // 2- Tüm Ürünleri Getirme
    @Cacheable(value = "products")
    public List<ProductResponse> getAllProducts() {
        System.out.println("🚨 DİKKAT 🚨 -> LİSTE POSTGRESQL VERİTABANINDAN ÇEKİLİYOR...");

        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // 3- Elasticsearch Akıllı Arama
    public List<ProductResponse> searchProducts(String keyword) {
        return productElasticRepository.searchByKeyword(keyword)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // 4- Gelişmiş Filtreleme (Postgres)
    public List<ProductResponse> getFilteredProducts(String category, Double minPrice, Double maxPrice) {
        List<Product> products;
        if (category != null && minPrice != null && maxPrice != null) {
            products = productRepository.findByCategoryAndPriceBetween(category, minPrice, maxPrice);
        } else if (category != null) {
            products = productRepository.findByCategory(category);
        } else if (minPrice != null && maxPrice != null) {
            products = productRepository.findByPriceBetween(minPrice, maxPrice);
        } else {
            products = productRepository.findAll();
        }

        return products.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // 5- Gelişmiş Filtreleme (Elasticsearch)
    public List<ProductResponse> searchFilteredProducts(String category, double minPrice, double maxPrice) {
        return productElasticRepository.findByCategoryAndPriceBetween(category, minPrice, maxPrice)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // YARDIMCI METOT: ProductDocument -> ProductResponse
    private ProductResponse mapToResponse(ProductDocument doc) {
        ProductResponse response = new ProductResponse();
        response.setId(Long.parseLong(doc.getId()));
        response.setName(doc.getName());
        response.setDescription(doc.getDescription());
        response.setPrice(doc.getPrice());
        response.setCategory(doc.getCategory());
        response.setStock(0);
        
        // Elastic'te imageUrl tutmadığımız için şimdilik boş dönebilir, 
        // fallback'leri React (Frontend) tarafı handle edecek veya Product Document güncellenecek.
        return response;
    }

    // YARDIMCI METOT: Saf veritabanı objesini (Product), Taşıma çantasına
    // (ProductResponse) çevirir
    private ProductResponse mapToResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setStock(product.getStock());
        response.setCategory(product.getCategory());
        response.setImageUrl(product.getImageUrl()); // Resim veritabanından DTO'ya taşınıyor
        return response;
    }
}

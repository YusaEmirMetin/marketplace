package com.marketplace.marketplace.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.marketplace.marketplace.dto.ProductRequest;
import com.marketplace.marketplace.dto.ProductResponse;
import com.marketplace.marketplace.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Satıcıların ürün eklediği İstek Yolu -> POST
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.createProduct(request));
    }

    // Tüm ürünleri getirme ve filtreleme -> GET /api/products?category=...&minPrice=...&maxPrice=...
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice
    ) {
        if (category != null || minPrice != null || maxPrice != null) {
            return ResponseEntity.ok(productService.getFilteredProducts(category, minPrice, maxPrice));
        }
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // Elasticsearch Akıllı Arama ve Filtreleme -> GET /search?keyword=...&category=...&minPrice=...&maxPrice=...
    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice
    ) {
        if (category != null && minPrice != null && maxPrice != null) {
            return ResponseEntity.ok(productService.searchFilteredProducts(category, minPrice, maxPrice));
        }
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }
}

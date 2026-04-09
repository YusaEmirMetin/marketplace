package com.marketplace.marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching; // İçe Aktarıldı (Import)

@SpringBootApplication
@EnableCaching // <-- BÜYÜ EKLENDİ! Artık Spring Boot hafıza (RAM) kullanmayı biliyor.
public class MarketplaceApplication {
	public static void main(String[] args) {
		SpringApplication.run(MarketplaceApplication.class, args);
	}
}

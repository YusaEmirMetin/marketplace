package com.marketplace.marketplace.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    // order-events konusunu dinler ve yeni sipariş gelince tetiklenir
    @KafkaListener(topics = "order-events", groupId = "marketplace-group")
    public void listenOrderEvents(String message) {
        System.out.println("📥 [KAFKA CONSUMER] Yeni sipariş olayı yakalandı: " + message);

        // Simülasyon: Burada stok düşülebilir, e-posta gönderilebilir
        // veya ödeme servisi tetiklenebilir.
        System.out.println("🚀 [OTO-İŞLEM] Sipariş hazırlık süreci başlatıldı...");
    }
}

package com.marketplace.marketplace.security;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;
    
    // Dakikada izin verilen maksimum istek sayısı
    private final int MAX_REQUESTS_PER_MINUTE = 50;

    public RateLimitInterceptor(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // İstemcinin IP adresini al
        String ipAddress = request.getRemoteAddr();
        
        // Hangi endpoint'e gidiyor? (Opsiyonel: Sadece spesifik bazı endpointleri limitleyebilirsiniz)
        // String path = request.getRequestURI();
        
        // Redis Anahtarı: rate_limit:192.168.1.1
        String redisKey = "rate_limit:" + ipAddress;

        // Sayacı artır ve mevcut sayıyı döndür
        Long currentRequests = redisTemplate.opsForValue().increment(redisKey);

        if (currentRequests != null && currentRequests == 1) {
            // Eğer sayaç yeni başladıysa, bu anahtarın ömrünü 1 dakika (60 sn) olarak ayarla
            redisTemplate.expire(redisKey, Duration.ofMinutes(1));
        }

        if (currentRequests != null && currentRequests > MAX_REQUESTS_PER_MINUTE) {
            // Limiti aştı!
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write("{ \"error\": \"Too Many Requests\", \"message\": \"Dakikalik istek limitinizi (" + MAX_REQUESTS_PER_MINUTE + ") astiniz. Lutfen biraz bekleyin.\" }");
            return false; // İsteğin devam etmesini engelle
        }

        return true; // İstek kurallara uygun, devam et
    }
}

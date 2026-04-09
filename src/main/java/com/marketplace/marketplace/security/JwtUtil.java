package com.marketplace.marketplace.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    // Bu key, tokenlarımızı imzalamak ve şifresini çözmek için kullanılacak çok gizli anahtardır! 
    // Gerçek dünyada bu kodun içinde açıkça bırakılmaz, environment variable (ör: application.properties) içinden çekilir.
    // 256-bit (32 byte) uzunluğunda Base64 formatında özel bir string'dir.
    private static final String SECRET_KEY = "3cfa76ef14937c1c0ea519f8fc057a80fcd04a7420f8e8bcd0a3f5b34c536fc1";

    // 1 - Token İçinden Kullanıcı Adını (Email) Çıkartma
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // 2 - Spesifik bir Claim'i (örneğin bitiş süresi vb.) çekmek için kullandığımız genel fonksiyon
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // 3 - Sisteme başarılı giriş yapan kullanıcıya vereceğimiz Token'ı Üretme
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>(); // Şimdilik içerisine ekstra yetki vb eklemiyoruz, boş.
        return createToken(claims, username);
    }

    // 4 - Token Oluşturma (Matbaa) Mantığı
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims) 
                .setSubject(subject) // Tokenın sahibi (kimlik). Projemizde Email'i kullanacağız
                .setIssuedAt(new Date(System.currentTimeMillis())) // Tokenın üretim saati
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // Geçerlilik süresi (10 saat)
                .signWith(getSignInKey(), SignatureAlgorithm.HS256) // Matbaa Mühürü! Değiştirmeye çalışırlarsa şifre bozulur.
                .compact(); // Birleştir ve okunabilir JWT formatına getir.
    }

    // 5 - Bize gelen Token doğru mu, bizim matbaadan mı çıkmış ve süresi geçerli mi?
    public Boolean validateToken(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }

    // --------- YARDIMCI FONKSİYONLAR ----------

    // Token'ın bitiş tarihi şuan ki tarihten önce mi kalmış?
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Token içinden Bitiş Tarihini çıkart
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Bütün şifreyi çözüp içerideki bilgileri (Claims) dışarı aktaran metod
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // String halindeki SECRET_KEY'imizi dijital imza yapmaya uygun şifreli byte array'e dönüştürüyor
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}

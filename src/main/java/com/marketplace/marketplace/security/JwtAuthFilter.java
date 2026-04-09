package com.marketplace.marketplace.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    // Dependecy Injection (Spring, kullanacağımız araçları buraya enjekte ediyor)
    public JwtAuthFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    // Her HTTP isteğinde "sadece 1 kez" çalışacak güvenlik duvarımız
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Gelen isteğin "Header" kısmında Authorization var mı diye bakıyoruz
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 2. Authorization yoksa veya "Bearer " (Taşıyıcı) kelimesi ile başlamıyorsa bizlik bir bilet yoktur.
        // İsteği engelleme, ama sisteme de tanıtma. Sadece işleyişe (filterChain) devam et diyoruz.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. "Bearer " kelimesi 7 harf (boşlukla beraber), token'ı bu kelimenin hemen sonrasından kesip alıyoruz.
        jwt = authHeader.substring(7);
        // Biletin (token) içindeki mail adresini JwtUtil (Matbaa) yardımıyla okuyoruz
        userEmail = jwtUtil.extractUsername(jwt);


        // 4. Eğer mail adresi boş değilse ve kullanıcı sisteme henüz kayıt edilmemişse (Context boşsa)
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            
            // Kullanıcıyı veritabanından çek (Bunu bir sonraki adımda yazacağımız UserDetailsService yapacak)
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            // Bilet "VALID" (Geçerli) ise, bileti yırtma ve adamı içeri al
            if (jwtUtil.validateToken(jwt, userDetails.getUsername())) {
                
                // Spring Security'nin dilinden konuşmamız gerekiyor. Adamı sisteme tanıtıyoruz.
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );
                // Kimlik kartına, kişinin IP adresi gibi ekstra istek bilgilerini ekliyoruz
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Adamı içeri al! Security Context (Sistemin Hafızası) güncellendi.
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        // 5. Biz sadece bileti onayladık. İsteği asıl gitmek istediği yere (örnek: Controllera) ilet
        filterChain.doFilter(request, response);
    }
}

package com.marketplace.marketplace.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

@Configuration // Bu sınıfın uygulama ilk kalktığında okunması gereken bir "Ayar" sınıfı olduğunu belirtir.
@EnableWebSecurity // Spring'in Web Security özelliklerini devreye soktuğumuzu söyler.
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;

    // Kendi yazdığımız güvenlik görevlisini ve Çevirmeni (CustomUserDetailsService) klasa alıyoruz
    public SecurityConfig(JwtAuthFilter jwtAuthFilter, UserDetailsService userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
    }

    // 1- İŞTE API'NİN ANA KURALLARI BURADA YAZILIYOR!
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(org.springframework.security.config.Customizer.withDefaults()) // WebMvcConfig'deki CORS ayarlarını Security katmanına da bildir
            .csrf(AbstractHttpConfigurer::disable) // JWT kullandığımız için CSRF korumasına gerek yok (Stateless bir yapıdayız).
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/error").permitAll() // A. Kritik Kural: Login, Kayıt Ol ve Hata sayfasına herkes girebilir.
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/products/**").permitAll() // B. Ürün liste ve arama herkese açık!
                .anyRequest().authenticated() // C. Kalan diğer BÜTÜN URL istekleri mutlak suretle kimlik/bilet gerektirir!
            )
            // Backend memory'sinde seans (Session) tutma, tamamen STATELESS çalış diyoruz. Herkes biletini getirmek zorunda.
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Şifre karşılaştırıcıyı ve Çevirmeni sisteme entegre et
            .authenticationProvider(authenticationProvider()) 
            // Ve en önemlisi: Adamlar Spring'in kendi güvenlik kontrolünden önce *bizim JwtAuthFilter* (güvenlik görevlisi) gişesinden geçsin.
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class); 
            
        return http.build();
    }

    // 2- SISTEME KENDI ÇEVIRMENİMİZİ VE ŞİFRE KIRICIYI TANITMA
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder()); // Parola güveliği için atanan araç
        return authProvider;
    }

    // Bu sınıf Login olurken kullanıcının girdiği şifreyle db'deki şifreyi kıyaslayan ana motordur (ileride kullanacağız)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // 3- ŞİFRELEME MEKANİZMASI (BCrypt)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 4- CORS (Cross-Origin) AYARLARI
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // React/Vite uygulamanızın adresine izin veriyoruz
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173", "http://127.0.0.1:5173"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}

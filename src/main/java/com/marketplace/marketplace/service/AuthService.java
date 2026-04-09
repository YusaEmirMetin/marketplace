package com.marketplace.marketplace.service;

import com.marketplace.marketplace.dto.AuthRequest;
import com.marketplace.marketplace.dto.AuthResponse;
import com.marketplace.marketplace.dto.RegisterRequest;
import com.marketplace.marketplace.entity.User;
import com.marketplace.marketplace.repository.UserRepository;
import com.marketplace.marketplace.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        // Yeni bir entity oluşturuyoruz
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole() != null ? request.getRole() : "USER");
        
        // KRİTİK NOKTA: Dışarıdan gelen "12345" şifresi artık burada şifreleniyor!
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // Veritabanına kaydet
        userRepository.save(user);

        // Kayıt olan adama anında giriş yapabilmesi için bir Bilet(Token) basıp ver
        String jwtToken = jwtUtil.generateToken(user.getEmail());
        return new AuthResponse(jwtToken);
    }

    public AuthResponse login(AuthRequest request) {
        // Spring Security'nin meşhur motoruna "Git db'ye bak bu adamın şifresi uyuyor mu" diyoruz.
        // Uymuyorsa arka planda sistem hata fırlatıp isteği keser. Uyuyorsa aşağı satıra geçer.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // Adam doğru! O zaman ona bir Bilet(Token) basıp ver
        String jwtToken = jwtUtil.generateToken(request.getEmail());
        return new AuthResponse(jwtToken);
    }
}

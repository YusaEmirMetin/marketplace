package com.marketplace.marketplace.security;

import com.marketplace.marketplace.entity.User;
import com.marketplace.marketplace.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Güvenlik görevlisinin, veya sistemin "Bu mailli adam kim, ne yetkisi var?" diye sorduğu yer burası
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Veritabanına inip adamı mail adresinden buluyoruz
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı: " + email));
        
        // Bulduğumuz kişiyi, yukarıda yazdığımız "Çevirmen" klasına koyup Spring'in huzuruna çıkarıyoruz
        return new CustomUserDetails(user);
    }
}

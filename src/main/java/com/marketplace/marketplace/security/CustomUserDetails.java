package com.marketplace.marketplace.security;

import com.marketplace.marketplace.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

// Çevirmen Sınıfımız: Spring'in UserDetails'ine, kendi User entity'mizi giydiriyoruz.
public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    // Kullanıcının "Rollerini/Yetkilerini" Spring'e veriyoruz (Veritabanındaki role örnek: USER, ADMIN)
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Spring Security rollerin başında her zaman "ROLE_" öneki olmasını sever.
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
    }

    @Override
    public String getPassword() {
        return user.getPassword(); // Kendi db'mizdeki şifreyi döndürüyoruz
    }

    @Override
    public String getUsername() {
        return user.getEmail(); // Biz projemizde kullanıcı adı olarak her zaman Email kullanacağız
    }

    // Aşağıdakiler "Hesap kilitli mi, Süresi doldu mu?" gibi gelişmiş güvenlik kuralları.
    // Şimdilik e-ticaret uygulamamızda hepsini "true" döndürerek hesapları engelsiz kabul ediyoruz.
    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}

package com.eczane.servis;

import com.eczane.depo.KullaniciRepository;
import com.eczane.varlik.Kullanici;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// خدمة مصادقة المستخدمين وتحميل تفاصيلهم لصالح Spring Security
@Service
public class KullaniciDetayServisi implements UserDetailsService {

    private final KullaniciRepository kullaniciDeposu;

    public KullaniciDetayServisi(KullaniciRepository kullaniciDeposu) {
        this.kullaniciDeposu = kullaniciDeposu;
    }

    // تحميل بيانات المستخدم عند تسجيل الدخول
    @Override
    public UserDetails loadUserByUsername(String kullaniciAdi) throws UsernameNotFoundException {
        Kullanici kullanici = kullaniciDeposu.findByKullaniciAdi(kullaniciAdi)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı: " + kullaniciAdi));

        String rolAdi = kullanici.getRol().startsWith("ROLE_")
                ? kullanici.getRol()
                : "ROLE_" + kullanici.getRol();

        return new User(
                kullanici.getKullaniciAdi(),
                kullanici.getSifre(),
                List.of(new SimpleGrantedAuthority(rolAdi))
        );
    }
}

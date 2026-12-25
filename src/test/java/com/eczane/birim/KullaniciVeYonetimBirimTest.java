package com.eczane.birim;

import com.eczane.depo.DoktorRepository;
import com.eczane.depo.HastaRepository;
import com.eczane.depo.KategoriRepository;
import com.eczane.depo.KullaniciRepository;
import com.eczane.depo.RolRepository;
import com.eczane.depo.TedarikciRepository;
import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.servis.KullaniciDetayServisi;
import com.eczane.servis.YonetimServisi;
import com.eczane.varlik.Hasta;
import com.eczane.varlik.Kullanici;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// اختبارات الوحدة لإدارة المستخدمين والأدوار والمرضى وقواعد الأمان
@Tag("birim")
@ExtendWith(MockitoExtension.class)
class KullaniciVeYonetimBirimTest {

    @Mock
    private KullaniciRepository kullaniciDeposu;
    @Mock
    private RolRepository rolDeposu;
    @Mock
    private KategoriRepository kategoriDeposu;
    @Mock
    private TedarikciRepository tedarikciDeposu;
    @Mock
    private HastaRepository hastaDeposu;
    @Mock
    private DoktorRepository doktorDeposu;
    @Mock
    private PasswordEncoder sifreKodlayici;

    @InjectMocks
    private YonetimServisi yonetimServisi;

    @InjectMocks
    private KullaniciDetayServisi kullaniciDetayServisi;

    // 1. اختبار إضافة مستخدم جديد مع تشفير كلمة المرور
    @Test
    @DisplayName("1. Kullanıcı ekleme şifreyi kodlamalı ve rolü standartlaştırmalıdır")
    void kullaniciEkleBasarili() {
        when(kullaniciDeposu.existsByKullaniciAdi("yeni_personel")).thenReturn(false);
        when(sifreKodlayici.encode("sifre123")).thenReturn("$2a$10$kodlanmis");
        when(kullaniciDeposu.save(any(Kullanici.class))).thenAnswer(c -> c.getArgument(0));

        Kullanici kayitli = yonetimServisi.kullaniciEkle("yeni_personel", "sifre123", "personel");

        assertThat(kayitli.getSifre()).isEqualTo("$2a$10$kodlanmis");
        assertThat(kayitli.getRol()).isEqualTo("PERSONEL");
    }

    // 2. اختبار منع تكرار اسم المستخدم وحماية حساب admin الأساسي من الحذف
    @Test
    @DisplayName("2. Aynı kullanıcı adı engellenmeli ve ana admin silinememelidir")
    void kullaniciTekrariVeAdminSilmeEngellenir() {
        when(kullaniciDeposu.existsByKullaniciAdi("eczaci")).thenReturn(true);
        assertThatThrownBy(() -> yonetimServisi.kullaniciEkle("eczaci", "123456", "ECZACI"))
                .isInstanceOf(IsKuraliIstisnasi.class);

        Kullanici admin = new Kullanici("admin", "hash", "ADMIN");
        admin.setId(1L);
        when(kullaniciDeposu.findById(1L)).thenReturn(Optional.of(admin));
        assertThatThrownBy(() -> yonetimServisi.kullaniciSil(1L))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("admin");
    }

    // 3. اختبار تحميل تفاصيل المستخدم وإضافة بادئة ROLE_ لصلاحيات Spring Security
    @Test
    @DisplayName("3. KullaniciDetayServisi rolü ROLE_ önekiyle yüklemeli, yokken hata vermelidir")
    void kullaniciDetayServisiCalisir() {
        when(kullaniciDeposu.findByKullaniciAdi("personel"))
                .thenReturn(Optional.of(new Kullanici("personel", "hash", "PERSONEL")));
        UserDetails detay = kullaniciDetayServisi.loadUserByUsername("personel");
        assertThat(detay.getAuthorities()).extracting("authority").containsExactly("ROLE_PERSONEL");

        when(kullaniciDeposu.findByKullaniciAdi("yok")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> kullaniciDetayServisi.loadUserByUsername("yok"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    // 4. اختبار التحقق من صحة رقم الهوية الوطنية وتفرده عند إضافة مريض
    @Test
    @DisplayName("4. Hasta eklemede 11 hane dışı veya tekrarlı TC Kimlik No engellenmelidir")
    void hastaTcKontrolu() {
        Hasta kisaTc = new Hasta("Ali Can", "12345", "05320001122", LocalDate.of(1995, 5, 5));
        assertThatThrownBy(() -> yonetimServisi.hastaEkle(kisaTc))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("11 haneli");

        Hasta tekrarTc = new Hasta("Ali Can", "11111111110", "05320001122", LocalDate.of(1995, 5, 5));
        when(hastaDeposu.existsByTcNo("11111111110")).thenReturn(true);
        assertThatThrownBy(() -> yonetimServisi.hastaEkle(tekrarTc))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("TC Kimlik No");

        verify(hastaDeposu, never()).save(any());
    }
}

package com.eczane.yapilandirma;

import com.eczane.depo.IlacRepository;
import com.eczane.depo.KullaniciRepository;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.Kullanici;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// مهيئ البيانات الأولية عند تشغيل النظام لأول مرة فقط
@Component
@Profile("!test")
public class VeriBaslatici implements CommandLineRunner {

    private final KullaniciRepository kullaniciDeposu;
    private final IlacRepository ilacDeposu;
    private final PasswordEncoder sifreKodlayici;

    public VeriBaslatici(KullaniciRepository kullaniciDeposu,
                         IlacRepository ilacDeposu,
                         PasswordEncoder sifreKodlayici) {
        this.kullaniciDeposu = kullaniciDeposu;
        this.ilacDeposu = ilacDeposu;
        this.sifreKodlayici = sifreKodlayici;
    }

    // إنشاء حساب مستخدم افتراضي وبعض الأدوية التجريبية إذا كانت الجداول فارغة
    @Override
    public void run(String... args) {
        if (kullaniciDeposu.count() == 0) {
            Kullanici eczaci = new Kullanici(
                    "eczaci",
                    sifreKodlayici.encode("123456"),
                    "ECZACI"
            );
            Kullanici yonetici = new Kullanici(
                    "admin",
                    sifreKodlayici.encode("admin123"),
                    "ADMIN"
            );
            kullaniciDeposu.save(eczaci);
            kullaniciDeposu.save(yonetici);
        }

        if (ilacDeposu.count() == 0) {
            ilacDeposu.save(new Ilac(
                    "Parol 500 mg Tablet",
                    "8699546010011",
                    "Ağrı Kesici",
                    45,
                    10,
                    LocalDate.now().plusMonths(10),
                    new BigDecimal("68.50")
            ));
            ilacDeposu.save(new Ilac(
                    "Augmentin 1000 mg Film Tablet",
                    "8699522090123",
                    "Antibiyotik",
                    6,
                    10,
                    LocalDate.now().plusMonths(6),
                    new BigDecimal("195.00")
            ));
            ilacDeposu.save(new Ilac(
                    "Majezik 100 mg Tablet",
                    "8699502090456",
                    "Antienflamatuar",
                    18,
                    8,
                    LocalDate.now().plusDays(15),
                    new BigDecimal("112.75")
            ));
            ilacDeposu.save(new Ilac(
                    "Benexol B12 Film Tablet",
                    "8699541090789",
                    "Vitamin",
                    3,
                    5,
                    LocalDate.now().plusDays(10),
                    new BigDecimal("240.00")
            ));
        }
    }
}

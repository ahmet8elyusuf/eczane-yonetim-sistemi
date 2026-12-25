package com.eczane.yapilandirma;

import com.eczane.depo.DoktorRepository;
import com.eczane.depo.HastaRepository;
import com.eczane.depo.IlacRepository;
import com.eczane.depo.KategoriRepository;
import com.eczane.depo.KullaniciRepository;
import com.eczane.depo.RolRepository;
import com.eczane.depo.TedarikciRepository;
import com.eczane.varlik.Doktor;
import com.eczane.varlik.Hasta;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.Kategori;
import com.eczane.varlik.Kullanici;
import com.eczane.varlik.Rol;
import com.eczane.varlik.Tedarikci;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// مهيئ البيانات الأولية عند تشغيل النظام دون المساس بالبيانات الموجودة مسبقاً
@Component
@Profile("!test")
public class VeriBaslatici implements CommandLineRunner {

    private final KullaniciRepository kullaniciDeposu;
    private final RolRepository rolDeposu;
    private final IlacRepository ilacDeposu;
    private final KategoriRepository kategoriDeposu;
    private final TedarikciRepository tedarikciDeposu;
    private final HastaRepository hastaDeposu;
    private final DoktorRepository doktorDeposu;
    private final PasswordEncoder sifreKodlayici;

    public VeriBaslatici(KullaniciRepository kullaniciDeposu,
                         RolRepository rolDeposu,
                         IlacRepository ilacDeposu,
                         KategoriRepository kategoriDeposu,
                         TedarikciRepository tedarikciDeposu,
                         HastaRepository hastaDeposu,
                         DoktorRepository doktorDeposu,
                         PasswordEncoder sifreKodlayici) {
        this.kullaniciDeposu = kullaniciDeposu;
        this.rolDeposu = rolDeposu;
        this.ilacDeposu = ilacDeposu;
        this.kategoriDeposu = kategoriDeposu;
        this.tedarikciDeposu = tedarikciDeposu;
        this.hastaDeposu = hastaDeposu;
        this.doktorDeposu = doktorDeposu;
        this.sifreKodlayici = sifreKodlayici;
    }

    // إنشاء الأدوار والمستخدمين والبيانات الأولية الناقصة فقط دون حذف أي سجل قائم
    @Override
    public void run(String... args) {
        if (!rolDeposu.existsByRolAdi("ADMIN")) {
            rolDeposu.save(new Rol("ADMIN", "Sistem yöneticisi ve kullanıcı yetkileri"));
        }
        if (!rolDeposu.existsByRolAdi("ECZACI")) {
            rolDeposu.save(new Rol("ECZACI", "İlaç, reçete, tedarikçi ve stok yönetimi"));
        }
        if (!rolDeposu.existsByRolAdi("PERSONEL")) {
            rolDeposu.save(new Rol("PERSONEL", "Satış, hasta kaydı ve temel stok görüntüleme"));
        }

        if (kullaniciDeposu.findByKullaniciAdi("eczaci").isEmpty()) {
            kullaniciDeposu.save(new Kullanici("eczaci", sifreKodlayici.encode("123456"), "ECZACI"));
        }
        if (kullaniciDeposu.findByKullaniciAdi("admin").isEmpty()) {
            kullaniciDeposu.save(new Kullanici("admin", sifreKodlayici.encode("admin123"), "ADMIN"));
        }
        if (kullaniciDeposu.findByKullaniciAdi("personel").isEmpty()) {
            kullaniciDeposu.save(new Kullanici("personel", sifreKodlayici.encode("123456"), "PERSONEL"));
        }

        if (kategoriDeposu.count() == 0) {
            kategoriDeposu.save(new Kategori("Ağrı Kesici", "Analjezik ve ateş düşürücüler"));
            kategoriDeposu.save(new Kategori("Antibiyotik", "Reçeteli antibakteriyel ilaçlar"));
            kategoriDeposu.save(new Kategori("Vitamin", "Vitamin ve mineral takviyeleri"));
            kategoriDeposu.save(new Kategori("Antienflamatuar", "İltihap giderici ilaçlar"));
        }

        if (tedarikciDeposu.count() == 0) {
            tedarikciDeposu.save(new Tedarikci("Selçuk Ecza Deposu", "02124440001", "siparis@selcukecza.example", "İstanbul"));
            tedarikciDeposu.save(new Tedarikci("Hedef Alliance", "02164440002", "destek@hedef.example", "Ankara"));
        }

        if (hastaDeposu.count() == 0) {
            hastaDeposu.save(new Hasta("Ayşe Yılmaz", "11111111110", "05321112233", LocalDate.of(1992, 5, 14)));
            hastaDeposu.save(new Hasta("Mehmet Demir", "22222222220", "05334445566", LocalDate.of(1985, 11, 3)));
        }

        if (doktorDeposu.count() == 0) {
            doktorDeposu.save(new Doktor("Dr. Zeynep Kaya", "Dahiliye", "DIP-10452"));
            doktorDeposu.save(new Doktor("Dr. Emre Şahin", "Aile Hekimliği", "DIP-20981"));
        }

        if (ilacDeposu.count() == 0) {
            ilacDeposu.save(new Ilac(
                    "Parol 500 mg Tablet", "8699546010011", "Ağrı Kesici",
                    45, 10, LocalDate.now().plusMonths(10), new BigDecimal("68.50")
            ));
            ilacDeposu.save(new Ilac(
                    "Augmentin 1000 mg Film Tablet", "8699522090123", "Antibiyotik",
                    6, 10, LocalDate.now().plusMonths(6), new BigDecimal("195.00")
            ));
            ilacDeposu.save(new Ilac(
                    "Majezik 100 mg Tablet", "8699502090456", "Antienflamatuar",
                    18, 8, LocalDate.now().plusDays(15), new BigDecimal("112.75")
            ));
            ilacDeposu.save(new Ilac(
                    "Benexol B12 Film Tablet", "8699541090789", "Vitamin",
                    3, 5, LocalDate.now().plusDays(10), new BigDecimal("240.00")
            ));
        }
    }
}

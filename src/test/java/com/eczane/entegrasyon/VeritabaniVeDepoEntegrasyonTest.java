package com.eczane.entegrasyon;

import com.eczane.depo.IlacRepository;
import com.eczane.depo.KullaniciRepository;
import com.eczane.depo.StokHareketRepository;
import com.eczane.servis.IlacServisi;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.Kullanici;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

// اختبارات التكامل الخاصة بالاتصال بقاعدة البيانات وطبقة المستودع وحفظ البيانات وتحديثها
@Tag("entegrasyon")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VeritabaniVeDepoEntegrasyonTest {

    @Autowired
    private DataSource veriKaynagi;

    @Autowired
    private IlacRepository ilacDeposu;

    @Autowired
    private StokHareketRepository stokHareketDeposu;

    @Autowired
    private KullaniciRepository kullaniciDeposu;

    @Autowired
    private IlacServisi ilacServisi;

    @Autowired
    private PasswordEncoder sifreKodlayici;

    @BeforeEach
    void testVerisiniTemizleVeHazirla() {
        stokHareketDeposu.deleteAll();
        ilacDeposu.deleteAll();
        kullaniciDeposu.deleteAll();

        kullaniciDeposu.save(new Kullanici(
                "testeczaci",
                sifreKodlayici.encode("123456"),
                "ECZACI"
        ));
    }

    // التحقق من اتصال قاعدة البيانات والوصول الآمن إليها
    @Test
    @DisplayName("1. Veritabanı bağlantısı aktif ve erişilebilir olmalıdır")
    void veritabaniBaglantisiDogrulanir() throws Exception {
        try (Connection baglanti = veriKaynagi.getConnection();
             PreparedStatement sorgu = baglanti.prepareStatement("SELECT 1");
             ResultSet sonuc = sorgu.executeQuery()) {
            assertThat(baglanti.isValid(5)).isTrue();
            assertThat(sonuc.next()).isTrue();
            assertThat(sonuc.getInt(1)).isEqualTo(1);

            DatabaseMetaData meta = baglanti.getMetaData();
            assertThat(meta.getDatabaseProductName()).isNotBlank();
        }
    }

    // التحقق من استعلامات وعمليات المستودع مباشرة
    @Test
    @DisplayName("2. Repository katmanı kayıt, arama ve kritik stok sorgularını çalıştırmalıdır")
    void repositoryIslemleriCalisir() {
        Ilac ilac = ilacDeposu.save(new Ilac(
                "Repository İlacı", "8699000100001", "Vitamin",
                4, 10, LocalDate.now().plusDays(15), new BigDecimal("75.00")
        ));

        assertThat(ilacDeposu.existsByBarkod("8699000100001")).isTrue();
        assertThat(ilacDeposu.findByBarkod("8699000100001")).isPresent();
        assertThat(ilacDeposu.kritikStoklariGetir()).extracting(Ilac::getId).contains(ilac.getId());
        assertThat(kullaniciDeposu.findByKullaniciAdi("testeczaci")).isPresent();
    }

    // اختبار حفظ البيانات في قاعدة البيانات وقراءتها بنجاح
    @Test
    @DisplayName("3. Veritabanına veri kaydetme ve okuma işlemleri doğru çalışmalıdır")
    void veritabaninaKaydetmeVeOkumaCalisir() {
        Ilac yeniIlac = new Ilac(
                "Aspirin 100 mg",
                "8699000111222",
                "Kalp Damar",
                30,
                10,
                LocalDate.now().plusMonths(8),
                new BigDecimal("45.00")
        );
        Ilac kayitli = ilacServisi.ilacEkle(yeniIlac);
        assertThat(kayitli.getId()).isNotNull();

        Ilac okunan = ilacServisi.ilacGetir(kayitli.getId());
        assertThat(okunan.getIlacAdi()).isEqualTo("Aspirin 100 mg");
        assertThat(okunan.getBarkod()).isEqualTo("8699000111222");
    }

    // اختبار تحديث معلومات الدواء في قاعدة البيانات
    @Test
    @DisplayName("4. İlaç bilgilerinin güncellenmesi veritabanına yansımalıdır")
    void ilacBilgisiGuncellemeCalisir() {
        Ilac kayitli = ilacServisi.ilacEkle(new Ilac(
                "Eski İlaç", "8699000222333", "Genel",
                15, 5, LocalDate.now().plusMonths(6), new BigDecimal("30.00")
        ));

        kayitli.setIlacAdi("Güncel İlaç");
        kayitli.setFiyat(new BigDecimal("52.50"));
        ilacServisi.ilacGuncelle(kayitli.getId(), kayitli);

        Ilac guncel = ilacServisi.ilacGetir(kayitli.getId());
        assertThat(guncel.getIlacAdi()).isEqualTo("Güncel İlaç");
        assertThat(guncel.getFiyat()).isEqualByComparingTo("52.50");
    }
}

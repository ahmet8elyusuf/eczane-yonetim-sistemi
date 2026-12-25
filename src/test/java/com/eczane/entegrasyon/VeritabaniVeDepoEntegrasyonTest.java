package com.eczane.entegrasyon;

import com.eczane.depo.DoktorRepository;
import com.eczane.depo.HastaRepository;
import com.eczane.depo.IlacRepository;
import com.eczane.depo.IslemKaydiRepository;
import com.eczane.depo.KategoriRepository;
import com.eczane.depo.KullaniciRepository;
import com.eczane.depo.ReceteRepository;
import com.eczane.depo.RolRepository;
import com.eczane.depo.SatisRepository;
import com.eczane.depo.SiparisRepository;
import com.eczane.depo.StokHareketRepository;
import com.eczane.depo.TedarikciRepository;
import com.eczane.servis.IlacServisi;
import com.eczane.servis.YonetimServisi;
import com.eczane.varlik.Doktor;
import com.eczane.varlik.Hasta;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.Kategori;
import com.eczane.varlik.Kullanici;
import com.eczane.varlik.Rol;
import com.eczane.varlik.Tedarikci;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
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

// اختبارات التكامل الخاصة بالاتصال بقاعدة البيانات والجداول الـ 15 وطبقة المستودع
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
    private RolRepository rolDeposu;
    @Autowired
    private KategoriRepository kategoriDeposu;
    @Autowired
    private TedarikciRepository tedarikciDeposu;
    @Autowired
    private HastaRepository hastaDeposu;
    @Autowired
    private DoktorRepository doktorDeposu;
    @Autowired
    private ReceteRepository receteDeposu;
    @Autowired
    private SatisRepository satisDeposu;
    @Autowired
    private SiparisRepository siparisDeposu;
    @Autowired
    private IslemKaydiRepository islemKaydiDeposu;
    @Autowired
    private IlacServisi ilacServisi;
    @Autowired
    private YonetimServisi yonetimServisi;
    @Autowired
    private PasswordEncoder sifreKodlayici;

    @BeforeEach
    void testVerisiniTemizleVeHazirla() {
        satisDeposu.deleteAll();
        siparisDeposu.deleteAll();
        receteDeposu.deleteAll();
        stokHareketDeposu.deleteAll();
        ilacDeposu.deleteAll();
        hastaDeposu.deleteAll();
        doktorDeposu.deleteAll();
        tedarikciDeposu.deleteAll();
        kategoriDeposu.deleteAll();
        islemKaydiDeposu.deleteAll();
        kullaniciDeposu.deleteAll();
        rolDeposu.deleteAll();

        kullaniciDeposu.save(new Kullanici("testeczaci", sifreKodlayici.encode("123456"), "ECZACI"));
    }

    // 1. التحقق من اتصال قاعدة البيانات والوصول الآمن إليها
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

    // 2. التحقق من استعلامات وعمليات المستودع مباشرة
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

    // 3. اختبار حفظ البيانات في قاعدة البيانات وقراءتها بنجاح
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

    // 4. اختبار تحديث معلومات الدواء في قاعدة البيانات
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

    // 5. التحقق من إنشاء جميع الجداول الـ 15 في قاعدة البيانات
    @Test
    @DisplayName("5. Veritabanında 15 eczane tablosunun tamamı oluşturulmuş olmalıdır")
    void onBesTabloDogrulanir() throws Exception {
        Set<String> tablolar = new HashSet<>();
        try (Connection baglanti = veriKaynagi.getConnection();
             ResultSet rs = baglanti.getMetaData().getTables(null, null, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                tablolar.add(rs.getString("TABLE_NAME").toLowerCase());
            }
        }

        assertThat(tablolar).contains(
                "ilaclar", "stok_hareketleri", "kullanicilar", "roller",
                "kategoriler", "tedarikciler", "hastalar", "doktorlar",
                "receteler", "recete_kalemleri", "satislar", "satis_kalemleri",
                "siparisler", "siparis_kalemleri", "islem_kayitlari"
        );
    }

    // 6. اختبار حفظ الكيانات المساندة (الأدوار، التصنيفات، الموردين، المرضى، الأطباء)
    @Test
    @DisplayName("6. Rol, kategori, tedarikçi, hasta ve doktor kayıtları kalıcı olmalıdır")
    void katalogVeHastaKayitlariCalisir() {
        Rol rol = yonetimServisi.rolEkle(new Rol("ECZACI", "Eczacı rolü"));
        Kategori kategori = yonetimServisi.kategoriEkle(new Kategori("Antibiyotik", "Açıklama"));
        Tedarikci tedarikci = yonetimServisi.tedarikciEkle(
                new Tedarikci("Ankara Ecza", "03120001122", "ank@ecza.example", "Ankara"));
        Hasta hasta = yonetimServisi.hastaEkle(
                new Hasta("Fatma Kaya", "99999999990", "05329998877", LocalDate.of(1988, 3, 12)));
        Doktor doktor = yonetimServisi.doktorEkle(new Doktor("Dr. Kemal", "Kardiyoloji", "DIP-9001"));

        assertThat(rolDeposu.findByRolAdi(rol.getRolAdi())).isPresent();
        assertThat(kategoriDeposu.existsByKategoriAdiIgnoreCase(kategori.getKategoriAdi())).isTrue();
        assertThat(tedarikciDeposu.existsByTedarikciAdiIgnoreCase(tedarikci.getTedarikciAdi())).isTrue();
        assertThat(yonetimServisi.hastaAra("99999999990")).extracting(Hasta::getId).contains(hasta.getId());
        assertThat(doktorDeposu.existsByDiplomaNo(doktor.getDiplomaNo())).isTrue();
    }
}

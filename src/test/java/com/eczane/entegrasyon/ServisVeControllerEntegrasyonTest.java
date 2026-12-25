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
import com.eczane.servis.IslemKaydiServisi;
import com.eczane.servis.SatisVeReceteServisi;
import com.eczane.servis.SiparisServisi;
import com.eczane.servis.YonetimServisi;
import com.eczane.varlik.Doktor;
import com.eczane.varlik.HareketTuru;
import com.eczane.varlik.Hasta;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.Kullanici;
import com.eczane.varlik.Recete;
import com.eczane.varlik.Satis;
import com.eczane.varlik.Siparis;
import com.eczane.varlik.StokHareketi;
import com.eczane.varlik.Tedarikci;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

// اختبارات التكامل لطبقة الخدمة والمبيعات والطلبات والوصفات ووحدات التحكم MVC
@Tag("entegrasyon")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ServisVeControllerEntegrasyonTest {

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
    private SatisVeReceteServisi satisVeReceteServisi;
    @Autowired
    private SiparisServisi siparisServisi;
    @Autowired
    private YonetimServisi yonetimServisi;
    @Autowired
    private IslemKaydiServisi islemKaydiServisi;
    @Autowired
    private PasswordEncoder sifreKodlayici;
    @Autowired
    private MockMvc mockMvc;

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

    // 1. اختبار تسجيل حركات المخزون وتحديث الرصيد عبر طبقة الخدمة
    @Test
    @DisplayName("1. Stok hareketlerinin kaydedilmesi veritabanında saklanmalıdır")
    void stokHareketiKaydetmeCalisir() {
        Ilac kayitli = ilacServisi.ilacEkle(new Ilac(
                "Stok Test İlacı", "8699000333444", "Ağrı Kesici",
                30, 5, LocalDate.now().plusMonths(6), new BigDecimal("60.00")
        ));

        ilacServisi.stokArtir(kayitli.getId(), 10, "Entegrasyon giriş");
        ilacServisi.stokAzalt(kayitli.getId(), 5, "Entegrasyon çıkış");

        assertThat(ilacServisi.ilacGetir(kayitli.getId()).getStokMiktari()).isEqualTo(35);

        List<StokHareketi> hareketler = stokHareketDeposu.findByIlacIdOrderByIslemTarihiDesc(kayitli.getId());
        assertThat(hareketler).hasSize(2);
        assertThat(hareketler).extracting(StokHareketi::getHareketTuru)
                .containsExactlyInAnyOrder(HareketTuru.GIRIS, HareketTuru.CIKIS);
    }

    // 2. اختبار عمليات وحدات التحكم (Controller) باستخدام MockMvc
    @Test
    @WithMockUser(username = "testeczaci", roles = {"ECZACI"})
    @DisplayName("2. Controller katmanı üzerinden ilaç ekleme, arama, güncelleme, silme ve stok işlemi çalışmalıdır")
    void controllerIslemleriCalisir() throws Exception {
        mockMvc.perform(get("/panel"))
                .andExpect(status().isOk())
                .andExpect(view().name("panel"));

        mockMvc.perform(post("/ilaclar/yeni")
                        .with(csrf())
                        .param("ilacAdi", "Nurofen Cold")
                        .param("barkod", "8699111222333")
                        .param("kategori", "Soğuk Algınlığı")
                        .param("stokMiktari", "20")
                        .param("minimumStok", "5")
                        .param("sonKullanmaTarihi", LocalDate.now().plusMonths(5).toString())
                        .param("fiyat", "98.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ilaclar"));

        Ilac kayitliIlac = ilacDeposu.findByBarkod("8699111222333").orElseThrow();

        mockMvc.perform(get("/ilaclar").param("arama", "Nurofen"))
                .andExpect(status().isOk())
                .andExpect(view().name("ilaclar"))
                .andExpect(model().attributeExists("ilaclar"));

        mockMvc.perform(post("/stok/artir")
                        .with(csrf())
                        .param("ilacId", kayitliIlac.getId().toString())
                        .param("miktar", "5")
                        .param("aciklama", "MVC Stok Girişi"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stok"));

        assertThat(ilacServisi.ilacGetir(kayitliIlac.getId()).getStokMiktari()).isEqualTo(25);

        mockMvc.perform(post("/stok/azalt")
                        .with(csrf())
                        .param("ilacId", kayitliIlac.getId().toString())
                        .param("miktar", "3")
                        .param("aciklama", "MVC Stok Çıkışı"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stok"));

        assertThat(ilacServisi.ilacGetir(kayitliIlac.getId()).getStokMiktari()).isEqualTo(22);

        mockMvc.perform(post("/ilaclar/duzenle/" + kayitliIlac.getId())
                        .with(csrf())
                        .param("ilacAdi", "Nurofen Cold Güncel")
                        .param("barkod", "8699111222333")
                        .param("kategori", "Soğuk Algınlığı")
                        .param("stokMiktari", "22")
                        .param("minimumStok", "5")
                        .param("sonKullanmaTarihi", LocalDate.now().plusMonths(6).toString())
                        .param("fiyat", "110.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ilaclar"));

        assertThat(ilacServisi.ilacGetir(kayitliIlac.getId()).getIlacAdi()).isEqualTo("Nurofen Cold Güncel");

        mockMvc.perform(post("/ilaclar/sil/" + kayitliIlac.getId())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ilaclar"));

        assertThat(ilacDeposu.findById(kayitliIlac.getId())).isEmpty();
    }

    // 3. اختبار تكامل الوصفة الطبية والمبيعات مع خصم المخزون
    @Test
    @DisplayName("3. Reçete ve satış entegrasyonu stoğu düşürmeli, hareket kaydetmeli ve reçeteyi kapatmalıdır")
    void receteVeSatisEntegrasyonu() {
        Ilac ilac = ilacServisi.ilacEkle(new Ilac(
                "Satış İlacı", "8699444555666", "Ağrı Kesici",
                30, 5, LocalDate.now().plusMonths(8), new BigDecimal("70.00")
        ));
        Hasta hasta = yonetimServisi.hastaEkle(
                new Hasta("Ahmet Ak", "44444444440", "05324445566", LocalDate.of(1990, 6, 15)));
        Doktor doktor = yonetimServisi.doktorEkle(new Doktor("Dr. Selin", "Dahiliye", "DIP-444"));

        Recete recete = satisVeReceteServisi.receteOlustur(
                "REC-ENT-1", hasta.getId(), doktor.getId(), ilac.getId(), 4, "Sabah akşam", "Not");
        Satis satis = satisVeReceteServisi.satisYap(
                "SAT-ENT-1", ilac.getId(), 4, hasta.getId(), recete.getId(), "testeczaci", "KART");

        assertThat(satis.getToplamTutar()).isEqualByComparingTo("280.00");
        assertThat(ilacServisi.ilacGetir(ilac.getId()).getStokMiktari()).isEqualTo(26);
        assertThat(receteDeposu.findById(recete.getId()).orElseThrow().getDurum()).isEqualTo("TESLIM_EDILDI");
        assertThat(stokHareketDeposu.findByIlacIdOrderByIslemTarihiDesc(ilac.getId()))
                .extracting(StokHareketi::getHareketTuru).containsExactly(HareketTuru.CIKIS);
    }

    // 4. اختبار تكامل طلب الشراء من المورد واستلامه لزيادة المخزون
    @Test
    @DisplayName("4. Tedarikçi siparişi teslim alındığında stok artmalı ve GIRIS hareketi yazılmalıdır")
    void siparisTeslimEntegrasyonu() {
        Ilac ilac = ilacServisi.ilacEkle(new Ilac(
                "Sipariş İlacı", "8699777888999", "Vitamin",
                10, 5, LocalDate.now().plusMonths(10), new BigDecimal("100.00")
        ));
        Tedarikci tedarikci = yonetimServisi.tedarikciEkle(
                new Tedarikci("Marmara Ecza", "02129998877", "m@ecza.example", "İstanbul"));

        Siparis siparis = siparisServisi.siparisOlustur(
                "SIP-ENT-1", tedarikci.getId(), ilac.getId(), 15, new BigDecimal("60.00"), "Acil stok");
        Siparis teslimEdilen = siparisServisi.siparisiTeslimAl(siparis.getId());

        assertThat(teslimEdilen.getDurum()).isEqualTo("TESLIM_ALINDI");
        assertThat(ilacServisi.ilacGetir(ilac.getId()).getStokMiktari()).isEqualTo(25);
        assertThat(stokHareketDeposu.findByIlacIdOrderByIslemTarihiDesc(ilac.getId()))
                .extracting(StokHareketi::getHareketTuru).containsExactly(HareketTuru.GIRIS);
    }

    // 5. اختبار تكامل شاشة المرضى عبر MockMvc
    @Test
    @WithMockUser(username = "testeczaci", roles = {"ECZACI"})
    @DisplayName("5. Hasta ekleme, arama ve güncelleme Controller katmanında çalışmalıdır")
    void hastaControllerEntegrasyonu() throws Exception {
        mockMvc.perform(post("/hastalar/yeni")
                        .with(csrf())
                        .param("adSoyad", "Zehra Çelik")
                        .param("tcNo", "55555555550")
                        .param("telefon", "05355554433"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/hastalar"));

        Hasta kayitli = hastaDeposu.findByTcNo("55555555550").orElseThrow();

        mockMvc.perform(get("/hastalar").param("arama", "Zehra"))
                .andExpect(status().isOk())
                .andExpect(view().name("hastalar"))
                .andExpect(model().attributeExists("hastalar"));

        mockMvc.perform(post("/hastalar/duzenle/" + kayitli.getId())
                        .with(csrf())
                        .param("adSoyad", "Zehra Çelik Güncel")
                        .param("tcNo", "55555555550")
                        .param("telefon", "05355554499"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/hastalar"));

        assertThat(yonetimServisi.hastaGetir(kayitli.getId()).getAdSoyad()).isEqualTo("Zehra Çelik Güncel");
    }

    // 6. اختبار تسجيل سجلات العمليات وعرضها للمدير
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("6. İşlem kayıtları veritabanına yazılmalı ve yönetici ekranında görüntülenmelidir")
    void islemKayitlariEntegrasyonu() throws Exception {
        islemKaydiServisi.kaydet("TEST_ISLEMI", "Entegrasyon audit kaydı");

        assertThat(islemKaydiServisi.tumKayitlariGetir()).hasSize(1);

        mockMvc.perform(get("/islem-kayitlari"))
                .andExpect(status().isOk())
                .andExpect(view().name("islem-kayitlari"))
                .andExpect(model().attributeExists("kayitlar"));
    }
}

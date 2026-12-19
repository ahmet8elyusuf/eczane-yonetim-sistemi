package com.eczane.entegrasyon;

import com.eczane.depo.IlacRepository;
import com.eczane.depo.KullaniciRepository;
import com.eczane.depo.StokHareketRepository;
import com.eczane.servis.IlacServisi;
import com.eczane.varlik.HareketTuru;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.Kullanici;
import com.eczane.varlik.StokHareketi;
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

// اختبارات التكامل لطبقة الخدمة وسجل حركات المخزون ووحدات التحكم MVC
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
    private IlacServisi ilacServisi;

    @Autowired
    private PasswordEncoder sifreKodlayici;

    @Autowired
    private MockMvc mockMvc;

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

    // اختبار تسجيل حركات المخزون وتحديث الرصيد عبر طبقة الخدمة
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

    // اختبار عمليات وحدات التحكم (Controller) باستخدام MockMvc
    @Test
    @WithMockUser(username = "testeczaci", roles = {"ECZACI"})
    @DisplayName("2. Controller katmanı üzerinden ilaç ekleme, arama ve stok işlemi çalışmalıdır")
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
}

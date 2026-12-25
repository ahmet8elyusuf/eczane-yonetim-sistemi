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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// اختبارات التكامل للتحقق من صلاحيات الأدوار الثلاثة (ADMIN, ECZACI, PERSONEL) ومنع الوصول غير المصرح به
@Tag("entegrasyon")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class YetkilendirmeEntegrasyonTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private SatisRepository satisDeposu;
    @Autowired
    private SiparisRepository siparisDeposu;
    @Autowired
    private ReceteRepository receteDeposu;
    @Autowired
    private StokHareketRepository stokHareketDeposu;
    @Autowired
    private IlacRepository ilacDeposu;
    @Autowired
    private HastaRepository hastaDeposu;
    @Autowired
    private DoktorRepository doktorDeposu;
    @Autowired
    private TedarikciRepository tedarikciDeposu;
    @Autowired
    private KategoriRepository kategoriDeposu;
    @Autowired
    private IslemKaydiRepository islemKaydiDeposu;
    @Autowired
    private KullaniciRepository kullaniciDeposu;
    @Autowired
    private RolRepository rolDeposu;

    @BeforeEach
    void temizle() {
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
    }

    // 1. منع المستخدم غير المسجل من الوصول للصفحات المحمية
    @Test
    @DisplayName("1. Giriş yapmamış kullanıcı korumalı sayfalardan giriş ekranına yönlendirilmelidir")
    void girissizErisimEngellenir() throws Exception {
        mockMvc.perform(get("/panel"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/giris"));

        mockMvc.perform(get("/satislar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/giris"));
    }

    // 2. التحقق من صلاحيات دور PERSONEL ومنعه من الصفحات الإدارية والطبية المحظورة
    @Test
    @WithMockUser(username = "personel", roles = {"PERSONEL"})
    @DisplayName("2. PERSONEL rolü satış/hasta ekranlarına erişebilmeli, yetkisiz sayfalarda 403 almalıdır")
    void personelYetkiSinirlariCalisir() throws Exception {
        mockMvc.perform(get("/panel")).andExpect(status().isOk());
        mockMvc.perform(get("/ilaclar")).andExpect(status().isOk());
        mockMvc.perform(get("/satislar")).andExpect(status().isOk());
        mockMvc.perform(get("/hastalar")).andExpect(status().isOk());

        mockMvc.perform(get("/ilaclar/yeni"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/yetkisiz"));
        mockMvc.perform(get("/receteler"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/siparisler"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/kullanicilar"))
                .andExpect(status().isForbidden());
    }

    // 3. التحقق من صلاحيات دور ECZACI ومنعه من شاشات الإدارة العليا الخاصة بـ ADMIN
    @Test
    @WithMockUser(username = "eczaci", roles = {"ECZACI"})
    @DisplayName("3. ECZACI rolü ilaç/reçete/sipariş ekranlarına erişebilmeli, admin ekranlarında 403 almalıdır")
    void eczaciYetkiSinirlariCalisir() throws Exception {
        mockMvc.perform(get("/ilaclar/yeni")).andExpect(status().isOk());
        mockMvc.perform(get("/receteler")).andExpect(status().isOk());
        mockMvc.perform(get("/siparisler")).andExpect(status().isOk());
        mockMvc.perform(get("/kategoriler")).andExpect(status().isOk());

        mockMvc.perform(get("/kullanicilar"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/yetkisiz"));
        mockMvc.perform(get("/islem-kayitlari"))
                .andExpect(status().isForbidden());
    }

    // 4. التحقق من صلاحيات دور ADMIN الكاملة
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("4. ADMIN rolü kullanıcılar ve işlem kayıtları dahil tüm ekranlara erişebilmelidir")
    void adminTamYetkiCalisir() throws Exception {
        mockMvc.perform(get("/kullanicilar")).andExpect(status().isOk());
        mockMvc.perform(get("/islem-kayitlari")).andExpect(status().isOk());
        mockMvc.perform(get("/siparisler")).andExpect(status().isOk());
        mockMvc.perform(get("/ai-analiz")).andExpect(status().isOk());
    }
}

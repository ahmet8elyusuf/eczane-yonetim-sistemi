package com.eczane.selenium;

import com.eczane.varlik.Ilac;
import com.eczane.varlik.Tedarikci;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import static org.assertj.core.api.Assertions.assertThat;

// اختبارات Selenium لشاشات التصنيفات، الموردين، الطلبات، المستخدمين، السجلات والذكاء الاصطناعي
@Tag("selenium")
class YonetimVeSiparisSeleniumTest extends TemelSeleniumTest {

    // 1. اختبار إضافة تصنيف جديد في شاشة التصنيفات
    @Test
    @DisplayName("1. Kategori ekleme işlemi kategori tablosunda görünmelidir")
    void kategoriEklemeTesti() {
        basariliGirisYap();
        menudenGit(By.id("nav-kategoriler"), "/kategoriler");

        alaniDoldur(By.id("kategoriAdi"), "Göz Damlası");
        alaniDoldur(By.id("aciklama"), "Oftalmolojik ürünler");
        formuGonder(By.id("kategoriForm"));

        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("Kategori başarıyla eklendi");
        assertThat(tarayici.findElement(By.id("kategoriTablosu")).getText()).contains("Göz Damlası");
    }

    // 2. اختبار إضافة مورد وإنشاء طلب شراء واستلامه لزيادة المخزون
    @Test
    @DisplayName("2. Tedarikçi ekleme, sipariş oluşturma ve teslim alma stoğu artırmalıdır")
    void tedarikciVeSiparisTeslimTesti() {
        Ilac ilac = ilacDeposu.save(new Ilac("Sipariş Selenium İlaç", "8699000333999", "Vitamin", 5, 3,
                LocalDate.now().plusMonths(12), new BigDecimal("90.00")));
        Tedarikci tedarikci = tedarikciDeposu.save(
                new Tedarikci("Ege Ecza", "02324440000", "ege@ecza.example", "İzmir"));

        basariliGirisYap();
        menudenGit(By.id("nav-tedarikciler"), "/tedarikciler");
        alaniDoldur(By.id("tedarikciAdi"), "Anadolu Ecza");
        alaniDoldur(By.id("telefon"), "03125550000");
        formuGonder(By.id("tedarikciForm"));
        bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));

        menudenGit(By.id("nav-siparisler"), "/siparisler");
        alaniDoldur(By.id("siparisNo"), "SIP-SEL-1");
        new Select(bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("tedarikciId"))))
                .selectByValue(tedarikci.getId().toString());
        new Select(tarayici.findElement(By.id("ilacId"))).selectByValue(ilac.getId().toString());
        alaniDoldur(By.id("miktar"), "10");
        alaniDoldur(By.id("birimMaliyet"), "45.00");
        formuGonder(By.id("siparisForm"));

        bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        guvenliTikla(By.cssSelector(".teslim-btn"));

        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("teslim alındı");
        assertThat(ilacDeposu.findById(ilac.getId()).orElseThrow().getStokMiktari()).isEqualTo(15);
    }

    // 3. اختبار إدارة المستخدمين وعرض سجلات العمليات بحساب ADMIN
    @Test
    @DisplayName("3. ADMIN rolü yeni kullanıcı ekleyebilmeli ve işlem kayıtlarını görebilmelidir")
    void adminKullaniciVeLogTesti() {
        kullaniciIleGirisYap("admin", "admin123");
        menudenGit(By.id("nav-kullanicilar"), "/kullanicilar");

        alaniDoldur(By.id("kullaniciAdi"), "yeni_personel");
        alaniDoldur(By.id("sifre"), "sifre123");
        new Select(tarayici.findElement(By.id("rol"))).selectByValue("PERSONEL");
        formuGonder(By.id("kullaniciForm"));

        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("Kullanıcı başarıyla eklendi");
        assertThat(tarayici.findElement(By.id("kullaniciTablosu")).getText()).contains("yeni_personel");

        menudenGit(By.id("nav-kayitlar"), "/islem-kayitlari");
        assertThat(tarayici.findElement(By.id("islemKayitTablosu")).getText()).contains("KULLANICI_EKLE");
    }

    // 4. اختبار فتح شاشة وكيل الذكاء الاصطناعي والتحقق من عرضها
    @Test
    @DisplayName("4. AI Test Ajanı ekranı yetkili kullanıcı için açılmalıdır")
    void aiAnalizEkraniTesti() {
        basariliGirisYap();
        menudenGit(By.id("nav-ai"), "/ai-analiz");
        assertThat(tarayici.getPageSource()).contains("Yapay Zekâ Destekli Test Ajanı");
    }
}

package com.eczane.selenium;

import com.eczane.varlik.Ilac;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.assertj.core.api.Assertions.assertThat;

// اختبارات Selenium لإدارة الأدوية (الإضافة، التحديث، الحذف، والبحث)
@Tag("selenium")
class IlacIslemleriSeleniumTest extends TemelSeleniumTest {

    // اختبار إضافة دواء جديد عبر الواجهة
    @Test
    @DisplayName("1. İlaç ekleme testi yeni ilacı tabloya eklemelidir")
    void ilacEklemeTesti() {
        basariliGirisYap();
        menudenGit(By.id("nav-ilaclar"), "/ilaclar");
        guvenliTikla(By.id("yeniIlacBtn"));
        bekle.until(ExpectedConditions.urlContains("/ilaclar/yeni"));
        sayfaYuklenmesiniBekle();

        alaniDoldur(By.id("ilacAdi"), "Dolorex 50 mg");
        alaniDoldur(By.id("barkod"), "8699000555111");
        alaniDoldur(By.id("kategori"), "Ağrı Kesici");
        alaniDoldur(By.id("stokMiktari"), "30");
        alaniDoldur(By.id("minimumStok"), "10");
        ((JavascriptExecutor) tarayici).executeScript(
                "var skt = document.getElementById('sonKullanmaTarihi');"
                        + "skt.value = '2028-12-31';"
                        + "skt.dispatchEvent(new Event('input', {bubbles: true}));"
                        + "skt.dispatchEvent(new Event('change', {bubbles: true}));"
                        + "var fiyat = document.getElementById('fiyat');"
                        + "fiyat.value = '120.50';"
                        + "fiyat.dispatchEvent(new Event('input', {bubbles: true}));"
                        + "fiyat.dispatchEvent(new Event('change', {bubbles: true}));");
        formuGonder(By.id("ilacForm"));

        bekle.until(ExpectedConditions.not(ExpectedConditions.urlContains("/yeni")));
        sayfaYuklenmesiniBekle();
        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("İlaç başarıyla eklendi");
        assertThat(tarayici.findElement(By.id("ilacTablosu")).getText()).contains("Dolorex 50 mg");
    }

    // اختبار تعديل بيانات دواء عبر الواجهة
    @Test
    @DisplayName("2. İlaç güncelleme testi mevcut ilacı güncellemelidir")
    void ilacGuncellemeTesti() {
        ilacDeposu.save(new Ilac("Arveles", "8699000666111", "Ağrı Kesici", 20, 5,
                LocalDate.now().plusMonths(10), new BigDecimal("95.00")));

        basariliGirisYap();
        menudenGit(By.id("nav-ilaclar"), "/ilaclar");
        guvenliTikla(By.cssSelector(".duzenle-btn"));
        bekle.until(ExpectedConditions.urlContains("/ilaclar/duzenle"));
        sayfaYuklenmesiniBekle();

        alaniDoldur(By.id("ilacAdi"), "Arveles 25 mg Güncel");
        formuGonder(By.id("ilacForm"));

        bekle.until(ExpectedConditions.not(ExpectedConditions.urlContains("/duzenle")));
        sayfaYuklenmesiniBekle();
        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("güncellendi");
        assertThat(tarayici.findElement(By.id("ilacTablosu")).getText()).contains("Arveles 25 mg Güncel");
    }

    // اختبار حذف دواء عبر الواجهة مع تأكيد الحذف الفعلي
    @Test
    @DisplayName("3. İlaç silme testi ilacı listeden kaldırmalıdır")
    void ilacSilmeTesti() {
        ilacDeposu.save(new Ilac("Silinecek İlaç", "8699000777111", "Test", 15, 5,
                LocalDate.now().plusMonths(6), new BigDecimal("40.00")));

        basariliGirisYap();
        menudenGit(By.id("nav-ilaclar"), "/ilaclar");

        // النقر على زر الحذف لفتح نافذة التأكيد ثم تأكيد الحذف الفعلي
        guvenliTikla(By.cssSelector(".sil-btn"));

        WebElement onayKutusu = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("silmeOnayKutusu")));
        assertThat(onayKutusu.getText()).contains("Silinecek İlaç");
        guvenliTikla(By.id("silmeOnaylaBtn"));

        sayfaYuklenmesiniBekle();
        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("başarıyla silindi");
        assertThat(tarayici.getPageSource()).doesNotContain("Silinecek İlaç");
    }

    // اختبار البحث عن الأدوية من مربع البحث
    @Test
    @DisplayName("4. İlaç arama testi aranan ilacı filtrelemelidir")
    void ilacAramaTesti() {
        ilacDeposu.save(new Ilac("Parol Tablet", "8699000888111", "Ağrı Kesici", 20, 5,
                LocalDate.now().plusMonths(6), new BigDecimal("60.00")));
        ilacDeposu.save(new Ilac("Klamoks Antibiyotik", "8699000888222", "Antibiyotik", 12, 4,
                LocalDate.now().plusMonths(6), new BigDecimal("180.00")));

        basariliGirisYap();
        menudenGit(By.id("nav-ilaclar"), "/ilaclar");

        alaniDoldur(By.id("aramaKutusu"), "Klamoks");
        formuGonder(By.cssSelector("form.arama-cubugu"));
        bekle.until(ExpectedConditions.urlContains("arama=Klamoks"));
        sayfaYuklenmesiniBekle();
        bekle.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector("#ilacTablosu tbody tr"), 1));

        WebElement tablo = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("ilacTablosu")));
        assertThat(tablo.getText()).contains("Klamoks Antibiyotik");
        assertThat(tablo.getText()).doesNotContain("Parol Tablet");
    }

    // 5. اختبار منع حفظ نموذج الدواء عند وجود باركود مكرر وإظهار رسالة خطأ
    @Test
    @DisplayName("5. Hatalı form/tekrarlı barkod girişinde hata mesajı gösterilmelidir")
    void hataliIlacFormGirisTesti() {
        ilacDeposu.save(new Ilac("Mevcut İlaç", "8699000999000", "Genel", 10, 2,
                LocalDate.now().plusMonths(6), new BigDecimal("50.00")));

        basariliGirisYap();
        menudenGit(By.id("nav-ilaclar"), "/ilaclar");
        guvenliTikla(By.id("yeniIlacBtn"));
        bekle.until(ExpectedConditions.urlContains("/ilaclar/yeni"));
        sayfaYuklenmesiniBekle();

        alaniDoldur(By.id("ilacAdi"), "Tekrarlı Barkod İlaç");
        alaniDoldur(By.id("barkod"), "8699000999000");
        alaniDoldur(By.id("kategori"), "Genel");
        alaniDoldur(By.id("stokMiktari"), "5");
        alaniDoldur(By.id("minimumStok"), "2");
        ((JavascriptExecutor) tarayici).executeScript(
                "document.getElementById('sonKullanmaTarihi').value = '2028-12-31';"
                        + "document.getElementById('fiyat').value = '40.00';");
        formuGonder(By.id("ilacForm"));

        sayfaYuklenmesiniBekle();
        WebElement hata = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("hataMesaji")));
        assertThat(hata.getText()).contains("barkod");
    }
}

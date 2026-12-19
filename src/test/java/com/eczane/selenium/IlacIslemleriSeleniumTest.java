package com.eczane.selenium;

import com.eczane.varlik.Ilac;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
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
        girisYap("eczaci", "123456");
        bekle.until(ExpectedConditions.urlContains("/panel"));
        guvenliTikla(By.id("nav-ilaclar"));
        bekle.until(ExpectedConditions.urlContains("/ilaclar"));
        guvenliTikla(By.id("yeniIlacBtn"));
        bekle.until(ExpectedConditions.urlContains("/ilaclar/yeni"));
        sayfaYuklenmesiniBekle();

        WebElement adAlani = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("ilacAdi")));
        adAlani.sendKeys("Dolorex 50 mg");
        tarayici.findElement(By.id("barkod")).sendKeys("8699000555111");
        tarayici.findElement(By.id("kategori")).sendKeys("Ağrı Kesici");
        WebElement stokAlani = tarayici.findElement(By.id("stokMiktari"));
        stokAlani.clear();
        stokAlani.sendKeys("30");
        WebElement minStokAlani = tarayici.findElement(By.id("minimumStok"));
        minStokAlani.clear();
        minStokAlani.sendKeys("10");
        ((JavascriptExecutor) tarayici).executeScript(
                "document.getElementById('sonKullanmaTarihi').value = '2028-12-31';"
                        + "document.getElementById('fiyat').value = '120.50';");
        guvenliTikla(By.id("kaydetBtn"));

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

        girisYap("eczaci", "123456");
        bekle.until(ExpectedConditions.urlContains("/panel"));
        guvenliTikla(By.id("nav-ilaclar"));
        bekle.until(ExpectedConditions.urlContains("/ilaclar"));
        guvenliTikla(By.cssSelector(".duzenle-btn"));
        bekle.until(ExpectedConditions.urlContains("/ilaclar/duzenle"));
        sayfaYuklenmesiniBekle();

        WebElement adAlani = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("ilacAdi")));
        adAlani.clear();
        adAlani.sendKeys("Arveles 25 mg Güncel");
        guvenliTikla(By.id("kaydetBtn"));

        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("güncellendi");
        assertThat(tarayici.findElement(By.id("ilacTablosu")).getText()).contains("Arveles 25 mg Güncel");
    }

    // اختبار حذف دواء عبر الواجهة مع تأكيد الحذف
    @Test
    @DisplayName("3. İlaç silme testi ilacı listeden kaldırmalıdır")
    void ilacSilmeTesti() {
        ilacDeposu.save(new Ilac("Silinecek İlaç", "8699000777111", "Test", 15, 5,
                LocalDate.now().plusMonths(6), new BigDecimal("40.00")));

        girisYap("eczaci", "123456");
        bekle.until(ExpectedConditions.urlContains("/panel"));
        guvenliTikla(By.id("nav-ilaclar"));
        bekle.until(ExpectedConditions.urlContains("/ilaclar"));
        sayfaYuklenmesiniBekle();

        WebElement silBtn = bekle.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".sil-btn")));
        silBtn.click();

        Alert onayKutusu = bekle.until(ExpectedConditions.alertIsPresent());
        onayKutusu.accept();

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

        girisYap("eczaci", "123456");
        bekle.until(ExpectedConditions.urlContains("/panel"));
        guvenliTikla(By.id("nav-ilaclar"));
        bekle.until(ExpectedConditions.urlContains("/ilaclar"));
        sayfaYuklenmesiniBekle();

        bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("aramaKutusu"))).sendKeys("Klamoks");
        guvenliTikla(By.id("araBtn"));
        bekle.until(ExpectedConditions.urlContains("arama=Klamoks"));
        sayfaYuklenmesiniBekle();

        WebElement tablo = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("ilacTablosu")));
        assertThat(tablo.getText()).contains("Klamoks Antibiyotik");
        assertThat(tablo.getText()).doesNotContain("Parol Tablet");
    }
}

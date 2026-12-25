package com.eczane.selenium;

import com.eczane.varlik.Ilac;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.assertj.core.api.Assertions.assertThat;

// اختبارات Selenium لتسجيل الدخول، الخروج، التنبيهات، والتحقق من صلاحيات الأدوار
@Tag("selenium")
class GirisVePanelSeleniumTest extends TemelSeleniumTest {

    // 1. اختبار تسجيل الدخول الصحيح والوصول إلى لوحة التحكم
    @Test
    @DisplayName("1. Kullanıcı giriş testi başarılı olmalıdır")
    void kullaniciGirisTesti() {
        basariliGirisYap();
        assertThat(tarayici.getPageSource()).contains("Ana Kontrol Paneli");
    }

    // 2. اختبار رفض تسجيل الدخول بكلمة مرور خاطئة
    @Test
    @DisplayName("2. Hatalı giriş testi hata mesajı göstermelidir")
    void hataliGirisTesti() {
        girisYap("eczaci", "yanlis_sifre");
        WebElement hata = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("hataMesaji")));
        assertThat(hata.getText()).contains("Kullanıcı adı veya şifre hatalı");
    }

    // 3. اختبار ظهور تنبيه المخزون الحرج في لوحة التحكم
    @Test
    @DisplayName("3. Kritik stok uyarısı testi panelde kritik ilacı göstermelidir")
    void kritikStokUyarisiTesti() {
        ilacDeposu.save(new Ilac("Kritik İlaç X", "8699000999333", "Genel", 2, 10,
                LocalDate.now().plusMonths(8), new BigDecimal("50.00")));

        basariliGirisYap();
        WebElement kritikBolum = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("kritik-stok-listesi")));
        assertThat(kritikBolum.getText()).contains("Kritik İlaç X").contains("Kritik Stok");
    }

    // 4. اختبار ظهور تنبيه اقتراب تاريخ انتهاء الصلاحية في لوحة التحكم
    @Test
    @DisplayName("4. Son kullanma tarihi uyarısı testi yaklaşan ilacı göstermelidir")
    void sonKullanmaTarihiUyarisiTesti() {
        ilacDeposu.save(new Ilac("SKT Yakın İlaç Y", "8699000999444", "Vitamin", 25, 5,
                LocalDate.now().plusDays(12), new BigDecimal("85.00")));

        basariliGirisYap();
        WebElement sktBolum = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("skt-uyari-listesi")));
        assertThat(sktBolum.getText()).contains("SKT Yakın İlaç Y").contains("SKT Yaklaşıyor");
    }

    // 5. اختبار تسجيل الخروج وعرض رسالة الخروج
    @Test
    @DisplayName("5. Çıkış yapma testi oturumu sonlandırmalı ve giriş sayfasına dönmelidir")
    void cikisYapmaTesti() {
        basariliGirisYap();
        formuGonder(By.id("cikisForm"));
        bekle.until(ExpectedConditions.urlContains("/giris"));
        WebElement bilgi = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("bilgiMesaji")));
        assertThat(bilgi.getText()).contains("çıkış yaptınız");
    }

    // 6. اختبار منع دور PERSONEL من الصفحات غير المصرح بها وفتح شاشة التنبيهات
    @Test
    @DisplayName("6. PERSONEL rolü yetkisiz sayfada engellenmeli ve uyarılar sayfasını açabilmelidir")
    void personelYetkiVeUyarilarTesti() {
        kullaniciIleGirisYap("personel", "123456");

        menudenGit(By.id("nav-uyarilar"), "/uyarilar");
        assertThat(tarayici.getPageSource()).contains("Kritik Stok ve SKT Uyarıları");

        tarayici.get(adres("/kullanicilar"));
        sayfaYuklenmesiniBekle();
        WebElement yetkisizBaslik = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("yetkisizBaslik")));
        assertThat(yetkisizBaslik.getText()).contains("Yetkisiz Erişim");
    }
}

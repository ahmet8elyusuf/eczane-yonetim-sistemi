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

// اختبارات Selenium لتسجيل الدخول والتنبيهات في لوحة التحكم
@Tag("selenium")
class GirisVePanelSeleniumTest extends TemelSeleniumTest {

    // اختبار تسجيل الدخول الصحيح والوصول إلى لوحة التحكم
    @Test
    @DisplayName("1. Kullanıcı giriş testi başarılı olmalıdır")
    void kullaniciGirisTesti() {
        girisYap("eczaci", "123456");
        bekle.until(ExpectedConditions.urlContains("/panel"));
        sayfaYuklenmesiniBekle();
        assertThat(tarayici.getPageSource()).contains("Ana Kontrol Paneli");
    }

    // اختبار رفض تسجيل الدخول بكلمة مرور خاطئة
    @Test
    @DisplayName("2. Hatalı giriş testi hata mesajı göstermelidir")
    void hataliGirisTesti() {
        girisYap("eczaci", "yanlis_sifre");
        WebElement hata = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("hataMesaji")));
        assertThat(hata.getText()).contains("Kullanıcı adı veya şifre hatalı");
    }

    // اختبار ظهور تنبيه المخزون الحرج في لوحة التحكم
    @Test
    @DisplayName("3. Kritik stok uyarısı testi panelde kritik ilacı göstermelidir")
    void kritikStokUyarisiTesti() {
        ilacDeposu.save(new Ilac("Kritik İlaç X", "8699000999333", "Genel", 2, 10,
                LocalDate.now().plusMonths(8), new BigDecimal("50.00")));

        girisYap("eczaci", "123456");
        bekle.until(ExpectedConditions.urlContains("/panel"));
        WebElement kritikBolum = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("kritik-stok-listesi")));
        assertThat(kritikBolum.getText()).contains("Kritik İlaç X").contains("Kritik Stok");
    }

    // اختبار ظهور تنبيه اقتراب تاريخ انتهاء الصلاحية في لوحة التحكم
    @Test
    @DisplayName("4. Son kullanma tarihi uyarısı testi yaklaşan ilacı göstermelidir")
    void sonKullanmaTarihiUyarisiTesti() {
        ilacDeposu.save(new Ilac("SKT Yakın İlaç Y", "8699000999444", "Vitamin", 25, 5,
                LocalDate.now().plusDays(12), new BigDecimal("85.00")));

        girisYap("eczaci", "123456");
        bekle.until(ExpectedConditions.urlContains("/panel"));
        WebElement sktBolum = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("skt-uyari-listesi")));
        assertThat(sktBolum.getText()).contains("SKT Yakın İlaç Y").contains("SKT Yaklaşıyor");
    }
}

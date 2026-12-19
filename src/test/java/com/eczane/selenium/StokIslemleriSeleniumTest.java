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
import org.openqa.selenium.support.ui.Select;

import static org.assertj.core.api.Assertions.assertThat;

// اختبارات Selenium لعمليات زيادة وإنقاص المخزون وسجل الحركات
@Tag("selenium")
class StokIslemleriSeleniumTest extends TemelSeleniumTest {

    // اختبار زيادة المخزون وتسجيل الحركة في الواجهة
    @Test
    @DisplayName("1. Stok artırma testi stoğu artırmalı ve hareketi göstermelidir")
    void stokArtirmaTesti() {
        Ilac ilac = ilacDeposu.save(new Ilac("Calpol Şurup", "8699000999111", "Şurup", 10, 5,
                LocalDate.now().plusMonths(9), new BigDecimal("75.00")));

        basariliGirisYap();
        menudenGit(By.id("nav-stok"), "/stok");

        new Select(bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("artirIlacId"))))
                .selectByValue(ilac.getId().toString());
        sayiAlaniniDoldur(By.id("artirMiktar"), "7");
        tarayici.findElement(By.id("artirAciklama")).sendKeys("Selenium stok girişi");
        guvenliTikla(By.id("stokArtirBtn"));

        sayfaYuklenmesiniBekle();
        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("Stok başarıyla artırıldı");
        assertThat(tarayici.findElement(By.id("stokHareketTablosu")).getText())
                .contains("Calpol Şurup")
                .contains("Selenium stok girişi");
    }

    // اختبار إنقاص المخزون وتسجيل الحركة في الواجهة
    @Test
    @DisplayName("2. Stok azaltma testi stoğu azaltmalı ve hareketi göstermelidir")
    void stokAzaltmaTesti() {
        Ilac ilac = ilacDeposu.save(new Ilac("Ventolin İnhaler", "8699000999222", "Solunum", 20, 5,
                LocalDate.now().plusMonths(9), new BigDecimal("140.00")));

        basariliGirisYap();
        menudenGit(By.id("nav-stok"), "/stok");

        new Select(bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("azaltIlacId"))))
                .selectByValue(ilac.getId().toString());
        sayiAlaniniDoldur(By.id("azaltMiktar"), "4");
        tarayici.findElement(By.id("azaltAciklama")).sendKeys("Selenium satış çıkışı");
        guvenliTikla(By.id("stokAzaltBtn"));

        sayfaYuklenmesiniBekle();
        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("Stok başarıyla azaltıldı");
        assertThat(tarayici.findElement(By.id("stokHareketTablosu")).getText())
                .contains("Ventolin İnhaler")
                .contains("Selenium satış çıkışı");
    }
}

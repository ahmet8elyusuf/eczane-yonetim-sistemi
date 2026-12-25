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
        alaniDoldur(By.id("artirMiktar"), "7");
        alaniDoldur(By.id("artirAciklama"), "Selenium stok girişi");
        formuGonder(By.id("stokArtirForm"));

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
        alaniDoldur(By.id("azaltMiktar"), "4");
        alaniDoldur(By.id("azaltAciklama"), "Selenium satış çıkışı");
        formuGonder(By.id("stokAzaltForm"));

        sayfaYuklenmesiniBekle();
        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("Stok başarıyla azaltıldı");
        assertThat(tarayici.findElement(By.id("stokHareketTablosu")).getText())
                .contains("Ventolin İnhaler")
                .contains("Selenium satış çıkışı");
    }

    // 3. اختبار منع إنقاص المخزون عند تجاوز الرصيد المتاح عبر الواجهة
    @Test
    @DisplayName("3. Yetersiz stokta azaltma denemesi hata mesajı göstermelidir")
    void yetersizStokAzaltmaUyarisiTesti() {
        Ilac ilac = ilacDeposu.save(new Ilac("Az Stok İlacı", "8699000999555", "Genel", 3, 2,
                LocalDate.now().plusMonths(9), new BigDecimal("60.00")));

        basariliGirisYap();
        menudenGit(By.id("nav-stok"), "/stok");

        new Select(bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("azaltIlacId"))))
                .selectByValue(ilac.getId().toString());
        alaniDoldur(By.id("azaltMiktar"), "10");
        formuGonder(By.id("stokAzaltForm"));

        sayfaYuklenmesiniBekle();
        WebElement hata = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("hataMesaji")));
        assertThat(hata.getText()).contains("Yetersiz stok");
    }
}

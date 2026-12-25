package com.eczane.selenium;

import com.eczane.varlik.Doktor;
import com.eczane.varlik.Hasta;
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

// اختبارات Selenium لشاشات المرضى والأطباء والوصفات والمبيعات
@Tag("selenium")
class SatisVeHastaSeleniumTest extends TemelSeleniumTest {

    // 1. اختبار إضافة مريض جديد والبحث عنه في صفحة المرضى
    @Test
    @DisplayName("1. Hasta ekleme ve arama akışı arayüzde çalışmalıdır")
    void hastaEklemeVeAramaTesti() {
        kullaniciIleGirisYap("personel", "123456");
        menudenGit(By.id("nav-hastalar"), "/hastalar");
        guvenliTikla(By.id("yeniHastaBtn"));
        bekle.until(ExpectedConditions.urlContains("/hastalar/yeni"));

        alaniDoldur(By.id("adSoyad"), "Elif Yıldız");
        alaniDoldur(By.id("tcNo"), "77777777770");
        alaniDoldur(By.id("telefon"), "05371112233");
        formuGonder(By.id("hastaForm"));

        bekle.until(ExpectedConditions.not(ExpectedConditions.urlContains("/yeni")));
        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("Hasta başarıyla eklendi");
        assertThat(tarayici.findElement(By.id("hastaTablosu")).getText()).contains("Elif Yıldız");
    }

    // 2. اختبار إتمام عملية بيع جديدة من الواجهة وتحديث جدول المبيعات
    @Test
    @DisplayName("2. Satış yapma işlemi satışı kaydetmeli ve stoğu düşürmelidir")
    void satisYapmaTesti() {
        Ilac ilac = ilacDeposu.save(new Ilac("Satış Test İlaç", "8699000111999", "Genel", 20, 5,
                LocalDate.now().plusMonths(8), new BigDecimal("80.00")));
        Hasta hasta = hastaDeposu.save(new Hasta("Hasan Ak", "88888888880", "05338889900", LocalDate.of(1991, 4, 4)));

        kullaniciIleGirisYap("personel", "123456");
        menudenGit(By.id("nav-satislar"), "/satislar");
        guvenliTikla(By.id("yeniSatisBtn"));
        bekle.until(ExpectedConditions.urlContains("/satislar/yeni"));

        alaniDoldur(By.id("satisNo"), "SAT-SEL-1");
        new Select(bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("ilacId"))))
                .selectByValue(ilac.getId().toString());
        alaniDoldur(By.id("miktar"), "2");
        new Select(tarayici.findElement(By.id("hastaId"))).selectByValue(hasta.getId().toString());
        formuGonder(By.id("satisForm"));

        bekle.until(ExpectedConditions.not(ExpectedConditions.urlContains("/yeni")));
        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("Satış başarıyla kaydedildi");
        assertThat(tarayici.findElement(By.id("satisTablosu")).getText()).contains("SAT-SEL-1");
        assertThat(ilacDeposu.findById(ilac.getId()).orElseThrow().getStokMiktari()).isEqualTo(18);
    }

    // 3. اختبار إضافة طبيب وإنشاء وصفة طبية من شاشات الأطباء والوصفات
    @Test
    @DisplayName("3. Doktor ve reçete oluşturma akışı arayüzde çalışmalıdır")
    void doktorVeReceteTesti() {
        Ilac ilac = ilacDeposu.save(new Ilac("Reçete İlacı", "8699000222999", "Antibiyotik", 15, 5,
                LocalDate.now().plusMonths(8), new BigDecimal("110.00")));
        Hasta hasta = hastaDeposu.save(new Hasta("Deniz Aydın", "66666666660", "05326667788", LocalDate.of(1989, 2, 2)));
        Doktor doktor = doktorDeposu.save(new Doktor("Dr. Burak Can", "KBB", "DIP-7788"));

        basariliGirisYap();
        menudenGit(By.id("nav-doktorlar"), "/doktorlar");
        alaniDoldur(By.id("adSoyad"), "Dr. Seda Koç");
        alaniDoldur(By.id("uzmanlik"), "Cildiye");
        alaniDoldur(By.id("diplomaNo"), "DIP-9900");
        formuGonder(By.id("doktorForm"));
        bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));

        menudenGit(By.id("nav-receteler"), "/receteler");
        guvenliTikla(By.id("yeniReceteBtn"));
        bekle.until(ExpectedConditions.urlContains("/receteler/yeni"));

        alaniDoldur(By.id("receteNo"), "REC-SEL-1");
        new Select(bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("hastaId"))))
                .selectByValue(hasta.getId().toString());
        new Select(tarayici.findElement(By.id("doktorId"))).selectByValue(doktor.getId().toString());
        new Select(tarayici.findElement(By.id("ilacId"))).selectByValue(ilac.getId().toString());
        alaniDoldur(By.id("miktar"), "1");
        formuGonder(By.id("receteForm"));

        bekle.until(ExpectedConditions.not(ExpectedConditions.urlContains("/yeni")));
        WebElement mesaj = bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("basariMesaji")));
        assertThat(mesaj.getText()).contains("Reçete başarıyla oluşturuldu");
        assertThat(tarayici.findElement(By.id("receteTablosu")).getText()).contains("REC-SEL-1");
    }
}

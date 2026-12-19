package com.eczane.selenium;

import com.eczane.depo.IlacRepository;
import com.eczane.depo.KullaniciRepository;
import com.eczane.depo.StokHareketRepository;
import com.eczane.varlik.Kullanici;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

// فئة أساسية مشتركة لاختبارات Selenium لإعداد المتصفح وتسجيل الدخول ومنع تكرار الكود
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
abstract class TemelSeleniumTest {

    @LocalServerPort
    protected int port;

    @Autowired
    protected IlacRepository ilacDeposu;

    @Autowired
    protected StokHareketRepository stokHareketDeposu;

    @Autowired
    protected KullaniciRepository kullaniciDeposu;

    @Autowired
    protected PasswordEncoder sifreKodlayici;

    protected WebDriver tarayici;
    protected WebDriverWait bekle;

    @BeforeEach
    void tarayiciVeVeriHazirla() {
        stokHareketDeposu.deleteAll();
        ilacDeposu.deleteAll();
        kullaniciDeposu.deleteAll();

        kullaniciDeposu.save(new Kullanici(
                "eczaci",
                sifreKodlayici.encode("123456"),
                "ECZACI"
        ));

        ChromeOptions secenekler = new ChromeOptions();
        secenekler.addArguments("--headless=new");
        secenekler.addArguments("--no-sandbox");
        secenekler.addArguments("--disable-dev-shm-usage");
        secenekler.addArguments("--disable-gpu");
        secenekler.addArguments("--window-size=1366,900");

        tarayici = new ChromeDriver(secenekler);
        tarayici.manage().window().setSize(new Dimension(1366, 900));
        bekle = new WebDriverWait(tarayici, Duration.ofSeconds(12));
    }

    @AfterEach
    void tarayiciyiKapat() {
        if (tarayici != null) {
            tarayici.quit();
        }
    }

    protected String adres(String yol) {
        return "http://localhost:" + port + yol;
    }

    // الانتظار حتى يكتمل تحميل المستند في المتصفح
    protected void sayfaYuklenmesiniBekle() {
        bekle.until(driver -> "complete".equals(
                ((JavascriptExecutor) driver).executeScript("return document.readyState")));
    }

    // النقر الموثوق على العناصر بعد اكتمال تحميل الصفحة
    protected void guvenliTikla(By secici) {
        sayfaYuklenmesiniBekle();
        WebElement eleman = bekle.until(ExpectedConditions.elementToBeClickable(secici));
        ((JavascriptExecutor) tarayici).executeScript("arguments[0].scrollIntoView({block: 'center'});", eleman);
        ((JavascriptExecutor) tarayici).executeScript("arguments[0].click();", eleman);
    }

    // تسجيل الدخول في المتصفح
    protected void girisYap(String kullaniciAdi, String sifre) {
        tarayici.get(adres("/giris"));
        sayfaYuklenmesiniBekle();
        bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("kullaniciAdi"))).sendKeys(kullaniciAdi);
        tarayici.findElement(By.id("sifre")).sendKeys(sifre);
        guvenliTikla(By.id("girisBtn"));
    }
}

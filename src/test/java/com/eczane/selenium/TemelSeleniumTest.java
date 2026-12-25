package com.eczane.selenium;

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
import com.eczane.varlik.Kullanici;
import com.eczane.varlik.Rol;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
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

// فئة أساسية مشتركة لاختبارات Selenium لإعداد المتصفح والأدوار الثلاثة وتسجيل الدخول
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
    protected RolRepository rolDeposu;
    @Autowired
    protected KategoriRepository kategoriDeposu;
    @Autowired
    protected TedarikciRepository tedarikciDeposu;
    @Autowired
    protected HastaRepository hastaDeposu;
    @Autowired
    protected DoktorRepository doktorDeposu;
    @Autowired
    protected ReceteRepository receteDeposu;
    @Autowired
    protected SatisRepository satisDeposu;
    @Autowired
    protected SiparisRepository siparisDeposu;
    @Autowired
    protected IslemKaydiRepository islemKaydiDeposu;
    @Autowired
    protected PasswordEncoder sifreKodlayici;

    protected WebDriver tarayici;
    protected WebDriverWait bekle;

    // مراقب للاختبار يطبع عنوان الصفحة عند الفشل لتسهيل التشخيص في CI/CD
    @RegisterExtension
    TestWatcher hataIzleyici = new TestWatcher() {
        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            if (tarayici != null) {
                try {
                    String hataMetni = tarayici.findElements(By.cssSelector(".mesaj-hata, .alan-hata"))
                            .stream()
                            .map(WebElement::getText)
                            .filter(s -> !s.isBlank())
                            .reduce((a, b) -> a + "; " + b)
                            .orElse("yok");
                    System.err.println("[SELENIUM-HATA] Test=" + context.getDisplayName()
                            + " | URL=" + tarayici.getCurrentUrl()
                            + " | Baslik=" + tarayici.getTitle()
                            + " | SayfaHatasi=" + hataMetni);
                } catch (Exception ignored) {
                }
                tarayici.quit();
                tarayici = null;
            }
        }

        @Override
        public void testSuccessful(ExtensionContext context) {
            if (tarayici != null) {
                tarayici.quit();
                tarayici = null;
            }
        }
    };

    @BeforeEach
    void tarayiciVeVeriHazirla() {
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

        rolDeposu.save(new Rol("ADMIN", "Yönetici"));
        rolDeposu.save(new Rol("ECZACI", "Eczacı"));
        rolDeposu.save(new Rol("PERSONEL", "Personel"));

        kullaniciDeposu.save(new Kullanici("eczaci", sifreKodlayici.encode("123456"), "ECZACI"));
        kullaniciDeposu.save(new Kullanici("admin", sifreKodlayici.encode("admin123"), "ADMIN"));
        kullaniciDeposu.save(new Kullanici("personel", sifreKodlayici.encode("123456"), "PERSONEL"));

        ChromeOptions secenekler = new ChromeOptions();
        secenekler.addArguments("--headless=new");
        secenekler.addArguments("--no-sandbox");
        secenekler.addArguments("--disable-dev-shm-usage");
        secenekler.addArguments("--disable-gpu");
        secenekler.addArguments("--remote-allow-origins=*");
        secenekler.addArguments("--window-size=1366,900");

        tarayici = new ChromeDriver(secenekler);
        tarayici.manage().window().setSize(new Dimension(1366, 900));
        bekle = new WebDriverWait(tarayici, Duration.ofSeconds(15));
    }

    @AfterEach
    void guvenliTarayiciKapat() {
        // يتم الإغلاق الأساسي عبر hataIzleyici بعد طباعة التشخيص
    }

    protected String adres(String yol) {
        return "http://localhost:" + port + yol;
    }

    // الانتظار حتى يكتمل تحميل المستند في المتصفح
    protected void sayfaYuklenmesiniBekle() {
        bekle.until(driver -> "complete".equals(
                ((JavascriptExecutor) driver).executeScript("return document.readyState")));
    }

    // النقر الموثوق على العناصر بعد التأكد من جاهزية الصفحة وقابلية النقر
    protected void guvenliTikla(By secici) {
        sayfaYuklenmesiniBekle();
        WebElement eleman = bekle.until(ExpectedConditions.elementToBeClickable(secici));
        ((JavascriptExecutor) tarayici).executeScript("arguments[0].click();", eleman);
    }

    // تعبئة حقول الإدخال النصية أو الرقمية مع ضمان ثبات القيمة داخل المتصفح
    protected void alaniDoldur(By secici, String deger) {
        WebElement alan = bekle.until(ExpectedConditions.elementToBeClickable(secici));
        alan.click();
        alan.clear();
        alan.sendKeys(deger);
        if (!deger.equals(alan.getAttribute("value"))) {
            ((JavascriptExecutor) tarayici).executeScript(
                    "arguments[0].value = arguments[1];"
                            + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                            + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                    alan, deger);
        }
        bekle.until(ExpectedConditions.attributeToBe(secici, "value", deger));
    }

    // إرسال النموذج مباشرةً لضمان استقرار التنفيذ في المتصفح غير المرئي
    protected void formuGonder(By formSecici) {
        sayfaYuklenmesiniBekle();
        WebElement form = bekle.until(ExpectedConditions.presenceOfElementLocated(formSecici));
        form.submit();
    }

    // تسجيل الدخول في المتصفح دون انتظار التحويل (لاختبار الدخول الخاطئ أيضاً)
    protected void girisYap(String kullaniciAdi, String sifre) {
        tarayici.get(adres("/giris"));
        sayfaYuklenmesiniBekle();
        bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("kullaniciAdi"))).sendKeys(kullaniciAdi);
        tarayici.findElement(By.id("sifre")).sendKeys(sifre);
        guvenliTikla(By.id("girisBtn"));
    }

    // تسجيل الدخول بحساب محدد والانتظار حتى اكتمال تحميل لوحة التحكم
    protected void kullaniciIleGirisYap(String kullaniciAdi, String sifre) {
        girisYap(kullaniciAdi, sifre);
        bekle.until(ExpectedConditions.urlContains("/panel"));
        sayfaYuklenmesiniBekle();
        bekle.until(ExpectedConditions.visibilityOfElementLocated(By.id("kart-toplam-ilac")));
    }

    // تسجيل الدخول الناجح بدور الصيدلي الافتراضي
    protected void basariliGirisYap() {
        kullaniciIleGirisYap("eczaci", "123456");
    }

    // الانتقال عبر قائمة التنقل مع التحقق من تغير العنوان واكتمال التحميل
    protected void menudenGit(By menuSecici, String beklenenUrlParca) {
        guvenliTikla(menuSecici);
        try {
            new WebDriverWait(tarayici, Duration.ofSeconds(4))
                    .until(ExpectedConditions.urlContains(beklenenUrlParca));
        } catch (Exception ilkDenemeHatasi) {
            guvenliTikla(menuSecici);
            bekle.until(ExpectedConditions.urlContains(beklenenUrlParca));
        }
        sayfaYuklenmesiniBekle();
    }
}

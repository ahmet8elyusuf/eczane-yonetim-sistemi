package com.eczane.yapayzeka;

import com.eczane.EczaneUygulamasi;
import com.eczane.depo.DoktorRepository;
import com.eczane.depo.HastaRepository;
import com.eczane.depo.IlacRepository;
import com.eczane.depo.KullaniciRepository;
import com.eczane.depo.RolRepository;
import com.eczane.varlik.Doktor;
import com.eczane.varlik.Hasta;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.Kullanici;
import com.eczane.varlik.Rol;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;

// منفذ آمن لتشغيل سيناريوهات الاختبار المولدة بالذكاء الاصطناعي داخل بيئة اختبار معزولة
public class AiTestSenaryoCalistirici {

    private static final Pattern CSRF_DESENI = Pattern.compile(
            "name=\"_csrf\"\\s+value=\"([^\"]+)\"|value=\"([^\"]+)\"\\s+name=\"_csrf\"");

    // تشغيل بيئة اختبار Spring Boot معزولة بقاعدة H2 ثم تنفيذ السيناريوهات وجمع السجلات
    public TestOrtamYurutmeRaporu guvenliTestOrtamindaCalistir(List<AiTestSenaryosu> senaryolar, Path projeKoku) {
        long baslangic = System.currentTimeMillis();
        Path logDosyasi = null;
        ConfigurableApplicationContext baglam = null;

        try {
            logDosyasi = Files.createTempFile("eczane-ai-test-", ".log");
            String dbAdi = "ai_ajan_test_" + System.currentTimeMillis();

            baglam = new SpringApplicationBuilder(EczaneUygulamasi.class)
                    .profiles("test")
                    .registerShutdownHook(false)
                    .run(
                            "--server.port=0",
                            "--spring.main.banner-mode=off",
                            "--spring.main.register-shutdown-hook=false",
                            "--spring.jmx.enabled=false",
                            "--spring.application.admin.enabled=false",
                            "--spring.datasource.hikari.register-mbeans=false",
                            "--spring.datasource.url=jdbc:h2:mem:" + dbAdi + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
                            "--spring.datasource.username=sa",
                            "--spring.datasource.password=",
                            "--spring.datasource.driver-class-name=org.h2.Driver",
                            "--spring.jpa.hibernate.ddl-auto=create-drop",
                            "--spring.sql.init.mode=never",
                            "--eczane.ai.api-key=",
                            "--logging.file.name=" + logDosyasi.toAbsolutePath()
                    );

            TestVeriKimlikleri kimlikler = testVerileriniHazirla(baglam);
            int port = ((WebServerApplicationContext) baglam).getWebServer().getPort();
            String temelAdres = "http://127.0.0.1:" + port;

            List<SenaryoCalistirmaSonucu> sonuclar = calistirHttpSenaryolari(temelAdres, senaryolar, kimlikler);
            String logOzeti = logDosyasiniOku(logDosyasi);
            return new TestOrtamYurutmeRaporu(sonuclar, logOzeti, System.currentTimeMillis() - baslangic);
        } catch (Exception hata) {
            List<SenaryoCalistirmaSonucu> hataSonucu = List.of(
                    new SenaryoCalistirmaSonucu("İzole Test Ortamı Başlatma", "SISTEM", "BOOT", "/",
                            false, 0, "", "Test ortamı başlatılamadı: " + hata.getMessage(),
                            System.currentTimeMillis() - baslangic)
            );
            String logOzeti = logDosyasi != null ? logDosyasiniOku(logDosyasi) : hata.getMessage();
            return new TestOrtamYurutmeRaporu(hataSonucu, logOzeti, System.currentTimeMillis() - baslangic);
        } finally {
            if (baglam != null) {
                baglam.close();
            }
            if (logDosyasi != null) {
                try {
                    Files.deleteIfExists(logDosyasi);
                } catch (IOException ignored) {
                }
            }
        }
    }

    // تعبئة بيانات اختبار أولية داخل قاعدة H2 المعزولة فقط دون المساس بقاعدة البيانات الحقيقية
    private TestVeriKimlikleri testVerileriniHazirla(ConfigurableApplicationContext baglam) {
        RolRepository rolDeposu = baglam.getBean(RolRepository.class);
        KullaniciRepository kullaniciDeposu = baglam.getBean(KullaniciRepository.class);
        IlacRepository ilacDeposu = baglam.getBean(IlacRepository.class);
        HastaRepository hastaDeposu = baglam.getBean(HastaRepository.class);
        DoktorRepository doktorDeposu = baglam.getBean(DoktorRepository.class);
        PasswordEncoder sifreKodlayici = baglam.getBean(PasswordEncoder.class);

        rolDeposu.save(new Rol("ADMIN", "Yönetici"));
        rolDeposu.save(new Rol("ECZACI", "Eczacı"));
        rolDeposu.save(new Rol("PERSONEL", "Personel"));

        kullaniciDeposu.save(new Kullanici("admin", sifreKodlayici.encode("admin123"), "ADMIN"));
        kullaniciDeposu.save(new Kullanici("eczaci", sifreKodlayici.encode("123456"), "ECZACI"));
        kullaniciDeposu.save(new Kullanici("personel", sifreKodlayici.encode("123456"), "PERSONEL"));

        Ilac normalIlac = ilacDeposu.save(new Ilac(
                "Parol 500mg Test", "8699525010011", "Ağrı Kesici",
                30, 10, LocalDate.now().plusMonths(12), new BigDecimal("45.50")));
        ilacDeposu.save(new Ilac(
                "Kritik Stok Şurup", "8699525010022", "Antibiyotik",
                3, 15, LocalDate.now().plusDays(15), new BigDecimal("120.00")));

        Hasta hasta = hastaDeposu.save(new Hasta("Test Hasta", "11111111110", "05320000000", LocalDate.of(1995, 4, 10)));
        Doktor doktor = doktorDeposu.save(new Doktor("Dr. Test Hekim", "Dahiliye", "DIP-TEST-1"));

        return new TestVeriKimlikleri(normalIlac.getId(), hasta.getId(), doktor.getId());
    }

    // تنفيذ كل سيناريو عبر HTTP مع إدارة الجلسة ورمز CSRF والتحقق من الحالة والمحتوى
    public List<SenaryoCalistirmaSonucu> calistirHttpSenaryolari(
            String temelAdres,
            List<AiTestSenaryosu> senaryolar,
            TestVeriKimlikleri kimlikler) {
        List<SenaryoCalistirmaSonucu> sonuclar = new ArrayList<>();
        int sayac = 1;

        for (AiTestSenaryosu senaryo : senaryolar) {
            long baslangic = System.currentTimeMillis();
            String temizYol = senaryo.yol() == null || !senaryo.yol().startsWith("/")
                    ? "/panel"
                    : yerTutuculariDoldur(senaryo.yol(), kimlikler, sayac);
            String rol = senaryo.rol() == null ? "ECZACI" : senaryo.rol().trim().toUpperCase(Locale.ROOT);
            String metot = senaryo.metot() == null ? "GET" : senaryo.metot().trim().toUpperCase(Locale.ROOT);

            try {
                CookieManager cerezYoneticisi = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
                HttpClient istemci = HttpClient.newBuilder()
                        .cookieHandler(cerezYoneticisi)
                        .followRedirects(HttpClient.Redirect.NEVER)
                        .connectTimeout(Duration.ofSeconds(10))
                        .build();

                if (!"ANONIM".equals(rol)) {
                    boolean girisBasarili = oturumAc(istemci, temelAdres, rol);
                    if (!girisBasarili) {
                        sonuclar.add(new SenaryoCalistirmaSonucu(
                                senaryo.ad(), rol, metot, temizYol, false, 401, "",
                                "Test oturumu açılamadı (" + rol + ")", System.currentTimeMillis() - baslangic));
                        sayac++;
                        continue;
                    }
                }

                HttpResponse<String> yanit;
                if ("POST".equals(metot)) {
                    String csrf = csrfAl(istemci, temelAdres, temizYol);
                    Map<String, String> formVerisi = new HashMap<>();
                    if (senaryo.parametreler() != null) {
                        for (Map.Entry<String, String> girdi : senaryo.parametreler().entrySet()) {
                            formVerisi.put(girdi.getKey(), yerTutuculariDoldur(girdi.getValue(), kimlikler, sayac));
                        }
                    }
                    if (csrf != null && !csrf.isBlank()) {
                        formVerisi.put("_csrf", csrf);
                    }
                    HttpRequest istek = HttpRequest.newBuilder()
                            .uri(URI.create(temelAdres + temizYol))
                            .timeout(Duration.ofSeconds(10))
                            .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                            .POST(HttpRequest.BodyPublishers.ofString(formKodla(formVerisi)))
                            .build();
                    yanit = istemci.send(istek, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                } else {
                    HttpRequest istek = HttpRequest.newBuilder()
                            .uri(URI.create(temelAdres + temizYol))
                            .timeout(Duration.ofSeconds(10))
                            .GET()
                            .build();
                    yanit = istemci.send(istek, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                }

                int gercekDurum = yanit.statusCode();
                String yonlendirme = yanit.headers().firstValue("Location").orElse("");
                String sayfaIcerigi = yanit.body() != null ? yanit.body() : "";

                // عند إعادة التوجيه 302 نقرأ الصفحة المستهدفة للتحقق من الرسائل والمحتوى الفعلي
                if (gercekDurum >= 300 && gercekDurum < 400 && !yonlendirme.isBlank()) {
                    String hedefAdres = yonlendirme.startsWith("http") ? yonlendirme : temelAdres + yonlendirme;
                    HttpResponse<String> hedefYanit = istemci.send(
                            HttpRequest.newBuilder().uri(URI.create(hedefAdres)).timeout(Duration.ofSeconds(10)).GET().build(),
                            HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                    if (hedefYanit.body() != null) {
                        sayfaIcerigi = hedefYanit.body();
                    }
                }

                List<String> hatalar = new ArrayList<>();
                if (senaryo.beklenenDurum() > 0 && gercekDurum != senaryo.beklenenDurum()) {
                    hatalar.add("Beklenen HTTP " + senaryo.beklenenDurum() + " yerine " + gercekDurum + " döndü");
                }
                if (senaryo.beklenenYonlendirme() != null && !senaryo.beklenenYonlendirme().isBlank()
                        && !yonlendirme.contains(senaryo.beklenenYonlendirme())) {
                    hatalar.add("Beklenen yönlendirme '" + senaryo.beklenenYonlendirme() + "' yerine '" + yonlendirme + "'");
                }
                if (senaryo.beklenenIcerik() != null && !senaryo.beklenenIcerik().isBlank()) {
                    String aranan = normalleştir(senaryo.beklenenIcerik());
                    String govde = normalleştir(sayfaIcerigi);
                    if (!govde.contains(aranan)) {
                        hatalar.add("Sayfada beklenen içerik bulunamadı: '" + senaryo.beklenenIcerik() + "'");
                    }
                }

                boolean gecti = hatalar.isEmpty();
                String aciklama = gecti
                        ? "Doğrulandı (HTTP " + gercekDurum + (yonlendirme.isBlank() ? "" : " -> " + yonlendirme) + ")"
                        : String.join("; ", hatalar);
                sonuclar.add(new SenaryoCalistirmaSonucu(
                        senaryo.ad(), rol, metot, temizYol, gecti, gercekDurum, yonlendirme,
                        aciklama, System.currentTimeMillis() - baslangic));
            } catch (Exception hata) {
                sonuclar.add(new SenaryoCalistirmaSonucu(
                        senaryo.ad(), rol, metot, temizYol, false, 0, "",
                        "İstek hatası: " + hata.getMessage(), System.currentTimeMillis() - baslangic));
            }
            sayac++;
        }
        return sonuclar;
    }

    private boolean oturumAc(HttpClient istemci, String temelAdres, String rol) throws IOException, InterruptedException {
        String kullanici = switch (rol) {
            case "ADMIN" -> "admin";
            case "PERSONEL" -> "personel";
            default -> "eczaci";
        };
        String sifre = "ADMIN".equals(rol) ? "admin123" : "123456";

        String csrf = csrfAl(istemci, temelAdres, "/giris");
        Map<String, String> form = new HashMap<>();
        form.put("kullaniciAdi", kullanici);
        form.put("sifre", sifre);
        if (csrf != null && !csrf.isBlank()) {
            form.put("_csrf", csrf);
        }

        HttpRequest girisIstegi = HttpRequest.newBuilder()
                .uri(URI.create(temelAdres + "/giris"))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(formKodla(form)))
                .build();
        HttpResponse<String> yanit = istemci.send(girisIstegi, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        String hedef = yanit.headers().firstValue("Location").orElse("");
        return yanit.statusCode() == 302 && !hedef.contains("hata");
    }

    private String csrfAl(HttpClient istemci, String temelAdres, String tercihEdilenYol)
            throws IOException, InterruptedException {
        List<String> adayYollar = "/giris".equals(tercihEdilenYol)
                ? List.of("/giris")
                : List.of("/panel", "/stok", "/ilaclar/yeni", "/giris");
        for (String yol : adayYollar) {
            if (yol == null || !yol.startsWith("/")) {
                continue;
            }
            HttpResponse<String> sayfa = istemci.send(
                    HttpRequest.newBuilder().uri(URI.create(temelAdres + yol)).timeout(Duration.ofSeconds(10)).GET().build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (sayfa.statusCode() == 200 && sayfa.body() != null) {
                Matcher eslesme = CSRF_DESENI.matcher(sayfa.body());
                if (eslesme.find()) {
                    String token = eslesme.group(1) != null ? eslesme.group(1) : eslesme.group(2);
                    if (token != null && !token.isBlank()) {
                        return token;
                    }
                }
            }
        }
        return null;
    }

    private String yerTutuculariDoldur(String metin, TestVeriKimlikleri kimlikler, int sayac) {
        if (metin == null) {
            return "";
        }
        String benzersizBarkod = "86999" + (System.currentTimeMillis() % 100000) + sayac;
        return metin
                .replace("{ILAC_ID}", String.valueOf(kimlikler.ilacId()))
                .replace("{HASTA_ID}", String.valueOf(kimlikler.hastaId()))
                .replace("{DOKTOR_ID}", String.valueOf(kimlikler.doktorId()))
                .replace("{BARKOD}", benzersizBarkod);
    }

    private String formKodla(Map<String, String> alanlar) {
        return alanlar.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)
                        + "=" + URLEncoder.encode(e.getValue() == null ? "" : e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }

    private String normalleştir(String metin) {
        return metin == null ? "" : metin.replaceAll("\\s+", " ").toLowerCase(new Locale("tr", "TR")).trim();
    }

    // قراءة أخطاء وتحذيرات سجل تشغيل التطبيق المؤقت لتحليلها من قبل الذكاء الاصطناعي
    private String logDosyasiniOku(Path logDosyasi) {
        if (logDosyasi == null || !Files.exists(logDosyasi)) {
            return "Uygulama log dosyası oluşmadı.";
        }
        try {
            List<String> tumSatirlar = Files.readAllLines(logDosyasi, StandardCharsets.UTF_8);
            List<String> onemliSatirlar = tumSatirlar.stream()
                    .filter(s -> s.contains("ERROR") || s.contains("WARN") || s.contains("Exception") || s.contains("Started EczaneUygulamasi"))
                    .toList();

            StringBuilder ozet = new StringBuilder();
            ozet.append("Toplam log satırı: ").append(tumSatirlar.size()).append("\n");
            if (!onemliSatirlar.isEmpty()) {
                ozet.append("--- Önemli Log Satırları (Started/WARN/ERROR) ---\n");
                int basla = Math.max(0, onemliSatirlar.size() - 40);
                for (int i = basla; i < onemliSatirlar.size(); i++) {
                    ozet.append(onemliSatirlar.get(i)).append("\n");
                }
            } else {
                ozet.append("WARN/ERROR kaydı oluşmadı.\n");
            }
            return ozet.length() > 3500 ? ozet.substring(0, 3500) + "\n...[kısaltıldı]" : ozet.toString();
        } catch (IOException hata) {
            return "Log dosyası okunamadı: " + hata.getMessage();
        }
    }

    // سجل يمثل سيناريو اختبار مولداً بالذكاء الاصطناعي
    public record AiTestSenaryosu(
            String ad,
            String rol,
            String metot,
            String yol,
            Map<String, String> parametreler,
            int beklenenDurum,
            String beklenenYonlendirme,
            String beklenenIcerik) {
    }

    // نتيجة تنفيذ سيناريو واحد على بيئة الاختبار
    public record SenaryoCalistirmaSonucu(
            String ad,
            String rol,
            String metot,
            String yol,
            boolean basarili,
            int gercekDurum,
            String gercekYonlendirme,
            String aciklama,
            long sureMs) {
    }

    // التقرير المجمع لنتائج التشغيل وسجلات الخادم
    public record TestOrtamYurutmeRaporu(
            List<SenaryoCalistirmaSonucu> sonuclar,
            String uygulamaLoglari,
            long toplamSureMs) {
    }

    // معرفات البيانات الأولية داخل بيئة الاختبار المعزولة
    public record TestVeriKimlikleri(Long ilacId, Long hastaId, Long doktorId) {
    }
}

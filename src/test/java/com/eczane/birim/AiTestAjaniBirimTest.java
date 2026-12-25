package com.eczane.birim;

import com.eczane.yapayzeka.AiTestAjaniServisi;
import com.eczane.yapayzeka.AiTestSenaryoCalistirici;
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

// اختبارات الوحدة لوكيل الذكاء الاصطناعي (التحقق من الصدق، جمع السياق، تحليل السجلات، وبناء التقرير)
@Tag("birim")
@Tag("ai")
class AiTestAjaniBirimTest {

    // 1. التأكد من عدم تزييف نتائج الذكاء الاصطناعي عند عدم توفر مفتاح API
    @Test
    @DisplayName("1. API anahtarı yokken AI ajanı sahte rapor üretmemeli ve açık uyarı dönmelidir")
    void apiAnahtariYokkenDurustUyariDoner() {
        AiTestAjaniServisi ajan = new AiTestAjaniServisi("gemini", "", "gemini-3.5-flash-lite", "");

        assertThat(ajan.yapayZekaHazirMi()).isFalse();

        AiTestAjaniServisi.AiAnalizSonucu sonuc = ajan.analizCalistir(Paths.get("."));
        assertThat(sonuc.basarili()).isFalse();
        assertThat(sonuc.icerik()).contains("AI_API_KEY");
    }

    // 2. التحقق من قراءة سياق المشروع والاختبارات بشكل آمن للقراءة فقط
    @Test
    @DisplayName("2. Proje bağlamı toplama mevcut gereksinim ve test dosyalarını okumalıdır")
    void projeBaglamiOkumaCalisir() throws Exception {
        AiTestAjaniServisi ajan = new AiTestAjaniServisi("gemini", "", "gemini-3.5-flash-lite", "");

        String baglam = ajan.projeBaglaminiTopla(Paths.get("."));

        assertThat(baglam).contains("PROJE GEREKSİNİMLERİ");
        assertThat(baglam).contains("MEVCUT TEST DOSYALARI");
    }

    // 3. التحقق من تضمين تقارير الأخطاء وسجلات Surefire في سياق التحليل
    @Test
    @DisplayName("3. Surefire hata raporları ve test kodları AI bağlamına dahil edilmelidir")
    void hataLoglariVeEksikTestBaglamiToplanir(@TempDir Path geciciProje) throws Exception {
        Path testKlasoru = geciciProje.resolve("src/test/java/com/eczane");
        Path raporKlasoru = geciciProje.resolve("target/surefire-reports");
        Files.createDirectories(testKlasoru);
        Files.createDirectories(raporKlasoru);

        Files.writeString(testKlasoru.resolve("OrnekTest.java"),
                "class OrnekTest { void stokTest() {} }", StandardCharsets.UTF_8);
        Files.writeString(raporKlasoru.resolve("OrnekTest.txt"),
                "Tests run: 2, Failures: 1 <<< FAILURE! Yetersiz stok hatası", StandardCharsets.UTF_8);

        AiTestAjaniServisi ajan = new AiTestAjaniServisi("gemini", "test-key", "gemini-3.5-flash-lite", "");
        String baglam = ajan.projeBaglaminiTopla(geciciProje);

        assertThat(baglam).contains("OrnekTest.java");
        assertThat(baglam).contains("Yetersiz stok hatası");
        assertThat(baglam).contains("Failures: 1");
    }

    // 4. اختبار تحليل الاستجابة من نقطة API محلية وإنشاء ملف التقرير الفعلي
    @Test
    @DisplayName("4. AI ajanı API yanıtını ayrıştırmalı ve analiz raporunu dosyaya yazmalıdır")
    void aiAnalizSonucuRaporDosyasiOlusturur(@TempDir Path geciciProje) throws Exception {
        Files.createDirectories(geciciProje.resolve("src/test/java"));
        AtomicReference<String> gelenIstek = new AtomicReference<>();

        HttpServer sahteSunucu = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        sahteSunucu.createContext("/gemini", istek -> {
            gelenIstek.set(new String(istek.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            String yanitJson = """
                    {"candidates":[{"content":{"parts":[{"text":"### 1. Proje Gereksinimleri Analizi\\nEksik senaryo: Yetkisiz erisim testi."}]}}]}
                    """;
            byte[] baytlar = yanitJson.getBytes(StandardCharsets.UTF_8);
            istek.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
            istek.sendResponseHeaders(200, baytlar.length);
            try (OutputStream cikti = istek.getResponseBody()) {
                cikti.write(baytlar);
            }
        });
        sahteSunucu.start();

        try {
            String adres = "http://127.0.0.1:" + sahteSunucu.getAddress().getPort() + "/gemini";
            AiTestAjaniServisi ajan = new AiTestAjaniServisi("gemini", "test-key", "gemini-3.5-flash-lite", adres);

            AiTestAjaniServisi.AiAnalizSonucu sonuc = ajan.analizCalistir(geciciProje);

            assertThat(sonuc.basarili()).isTrue();
            assertThat(sonuc.icerik()).contains("Proje Gereksinimleri Analizi");
            assertThat(gelenIstek.get()).contains("Eksik Test Senaryoları");

            Path raporDosyasi = geciciProje.resolve("raporlar/ai-ajan-raporu.md");
            assertThat(Files.exists(raporDosyasi)).isTrue();
            assertThat(ajan.kayitliRaporuOku(geciciProje)).contains("Yetkisiz erisim testi");
        } finally {
            sahteSunucu.stop(0);
        }
    }

    // 5. اختبار التعامل مع فشل استجابة API وإرجاع خطأ واضح دون كسر التطبيق
    @Test
    @DisplayName("5. AI API hata kodu döndüğünde ajan kontrollü hata raporu dönmelidir")
    void apiHatasindaKontrolluHataDoner(@TempDir Path geciciProje) throws Exception {
        HttpServer hataSunucusu = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        hataSunucusu.createContext("/hata", istek -> {
            byte[] yanit = "Rate limit exceeded".getBytes(StandardCharsets.UTF_8);
            istek.sendResponseHeaders(429, yanit.length);
            try (OutputStream cikti = istek.getResponseBody()) {
                cikti.write(yanit);
            }
        });
        hataSunucusu.start();

        try {
            String adres = "http://127.0.0.1:" + hataSunucusu.getAddress().getPort() + "/hata";
            AiTestAjaniServisi ajan = new AiTestAjaniServisi("gemini", "test-key", "gemini-3.5-flash-lite", adres);

            AiTestAjaniServisi.AiAnalizSonucu sonuc = ajan.analizCalistir(geciciProje);

            assertThat(sonuc.basarili()).isFalse();
            assertThat(sonuc.icerik()).contains("429");
        } finally {
            hataSunucusu.stop(0);
        }
    }

    // 6. اختبار توليد السيناريوهات بصيغة JSON وتشغيلها وتحليل النتائج والسجلات في التقرير النهائي
    @Test
    @DisplayName("6. AI ajanı ürettiği JSON senaryolarını çalıştırıp logları analiz raporuna dahil etmelidir")
    void aiSenaryoUretirCalistirirVeLogAnaliziRaporlar(@TempDir Path geciciProje) throws Exception {
        Files.createDirectories(geciciProje.resolve("src/test/java"));
        AtomicInteger cagriSayisi = new AtomicInteger(0);
        AtomicReference<String> sonIstekMetni = new AtomicReference<>();

        HttpServer aiSunucusu = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        aiSunucusu.createContext("/gemini", istek -> {
            int sira = cagriSayisi.incrementAndGet();
            sonIstekMetni.set(new String(istek.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            String yanitMetni = sira == 1
                    ? """
                      [{"ad":"Yetkisiz kullanıcı erişimi","rol":"PERSONEL","metot":"GET","yol":"/kullanicilar","parametreler":{},"beklenenDurum":403,"beklenenYonlendirme":"","beklenenIcerik":"Yetkisiz"}]
                      """
                    : "### 1. Proje Gereksinimleri Analizi\\nÇalıştırılan senaryo ve uygulama logları incelendi: 1/1 başarılı.";
            String govde = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":"
                    + new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(yanitMetni)
                    + "}]}}]}";
            byte[] baytlar = govde.getBytes(StandardCharsets.UTF_8);
            istek.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
            istek.sendResponseHeaders(200, baytlar.length);
            try (OutputStream cikti = istek.getResponseBody()) {
                cikti.write(baytlar);
            }
        });
        aiSunucusu.start();

        AiTestSenaryoCalistirici sahteCalistirici = new AiTestSenaryoCalistirici() {
            @Override
            public TestOrtamYurutmeRaporu guvenliTestOrtamindaCalistir(
                    List<AiTestSenaryosu> senaryolar, Path projeKoku) {
                return new TestOrtamYurutmeRaporu(
                        List.of(new SenaryoCalistirmaSonucu(
                                senaryolar.get(0).ad(), "PERSONEL", "GET", "/kullanicilar",
                                true, 403, "", "Doğrulandı (HTTP 403)", 18)),
                        "Started EczaneUygulamasi in 1.2s\nWARN/ERROR kaydı oluşmadı.",
                        18);
            }
        };

        try {
            String adres = "http://127.0.0.1:" + aiSunucusu.getAddress().getPort() + "/gemini";
            AiTestAjaniServisi ajan = new AiTestAjaniServisi(
                    "gemini", "test-key", "gemini-3.5-flash-lite", adres, sahteCalistirici);

            AiTestAjaniServisi.AiAnalizSonucu sonuc = ajan.analizCalistir(geciciProje);

            assertThat(cagriSayisi.get()).isEqualTo(2);
            assertThat(sonuc.basarili()).isTrue();
            assertThat(sonuc.icerik()).contains("Yetkisiz kullanıcı erişimi");
            assertThat(sonuc.icerik()).contains("BAŞARILI");
            assertThat(sonIstekMetni.get()).contains("AI TARAFINDAN ÇALIŞTIRILAN TEST SONUÇLARI");
            assertThat(sonIstekMetni.get()).contains("Started EczaneUygulamasi");
            assertThat(ajan.kayitliRaporuOku(geciciProje)).contains("Yetkisiz kullanıcı erişimi");
        } finally {
            aiSunucusu.stop(0);
        }
    }
}

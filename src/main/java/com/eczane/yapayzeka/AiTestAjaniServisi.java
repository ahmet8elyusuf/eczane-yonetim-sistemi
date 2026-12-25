package com.eczane.yapayzeka;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

// خدمة وكيل الاختبار المدعوم بالذكاء الاصطناعي الحقيقي لتحليل الاختبارات والسجلات
@Service
public class AiTestAjaniServisi {

    private final ObjectMapper jsonDonusturucu = new ObjectMapper();
    private final HttpClient httpIstemcisi;

    private String saglayici;
    private String apiAnahtari;
    private String modelAdi;
    private String ozelApiAdresi;
    private final AiTestSenaryoCalistirici senaryoCalistirici;

    @Autowired
    public AiTestAjaniServisi(
            @Value("${eczane.ai.provider:gemini}") String saglayici,
            @Value("${eczane.ai.api-key:}") String apiAnahtari,
            @Value("${eczane.ai.model:gemini-3.5-flash-lite}") String modelAdi,
            @Value("${eczane.ai.api-url:}") String ozelApiAdresi) {
        this(saglayici, apiAnahtari, modelAdi, ozelApiAdresi, new AiTestSenaryoCalistirici());
    }

    public AiTestAjaniServisi(
            String saglayici,
            String apiAnahtari,
            String modelAdi,
            String ozelApiAdresi,
            AiTestSenaryoCalistirici senaryoCalistirici) {
        System.setProperty("java.net.preferIPv4Stack", "true");
        this.httpIstemcisi = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        this.saglayici = saglayici;
        this.apiAnahtari = apiAnahtari;
        this.modelAdi = modelAdi;
        this.ozelApiAdresi = ozelApiAdresi;
        this.senaryoCalistirici = senaryoCalistirici != null ? senaryoCalistirici : new AiTestSenaryoCalistirici();
    }

    // التحقق من توفر إعدادات الذكاء الاصطناعي الحقيقية دون أي محاكاة وهمية
    public boolean yapayZekaHazirMi() {
        if ("ollama".equalsIgnoreCase(saglayici)) {
            return true;
        }
        return apiAnahtari != null && !apiAnahtari.trim().isEmpty();
    }

    // تشغيل تحليل الذكاء الاصطناعي: توليد سيناريوهات اختبار، تنفيذها في بيئة معزولة، وتحليل السجلات لإنتاج التقرير
    public AiAnalizSonucu analizCalistir(Path projeKoku) {
        if (!yapayZekaHazirMi()) {
            return new AiAnalizSonucu(
                    false,
                    saglayici,
                    modelAdi,
                    "AI_API_KEY tanımlı olmadığı için gerçek yapay zekâ test analizi çalıştırılamadı. "
                            + ".env dosyasına veya GitHub Secrets içine geçerli bir API anahtarı ekleyin "
                            + "(veya AI_PROVIDER=ollama olarak yerel model kullanın)."
            );
        }

        try {
            String projeBaglami = projeBaglaminiTopla(projeKoku);

            // الخطوة 1: الطلب من الذكاء الاصطناعي توليد سيناريوهات اختبار قابلة للتنفيذ بصيغة JSON
            String senaryoYaniti = modeleGonder(senaryoUretimIstemiOlustur(projeBaglami));
            List<AiTestSenaryoCalistirici.AiTestSenaryosu> senaryolar = senaryolariAyristir(senaryoYaniti);

            String calistirmaOzeti;
            String uygulamaLoglari;
            String tabloBolumu = "";
            boolean tumSenaryolarBasarili = true;

            if (!senaryolar.isEmpty()) {
                // الخطوة 2: تشغيل السيناريوهات المولدة فعلياً داخل بيئة اختبار H2 معزولة وآمنة
                AiTestSenaryoCalistirici.TestOrtamYurutmeRaporu yurutme =
                        senaryoCalistirici.guvenliTestOrtamindaCalistir(senaryolar, projeKoku);
                calistirmaOzeti = yurutmeOzetiniMetneCevir(yurutme);
                uygulamaLoglari = yurutme.uygulamaLoglari();
                tabloBolumu = yurutmeTablosuOlustur(yurutme);
                // إذا فشل أي سيناريو اختباري يُعتبر التحقق فاشلاً لإيقاف خط أنابيب CI/CD
                tumSenaryolarBasarili = !yurutme.sonuclar().isEmpty()
                        && yurutme.sonuclar().stream()
                        .allMatch(AiTestSenaryoCalistirici.SenaryoCalistirmaSonucu::basarili);
            } else {
                calistirmaOzeti = "Modelden çalıştırılabilir JSON senaryosu ayrıştırılamadı (yalnızca statik analiz yapıldı).";
                uygulamaLoglari = "Ek izole uygulama logu üretilmedi.";
            }

            // الخطوة 3: إرسال نتائج التنفيذ الحقيقية وسجلات الخادم إلى الذكاء الاصطناعي لتحليلها وكتابة التقرير
            String raporIstemi = istemOlustur(projeBaglami, calistirmaOzeti, uygulamaLoglari);
            String yanitMetni = modeleGonder(raporIstemi);
            String tamIcerik = tabloBolumu.isEmpty() ? yanitMetni : tabloBolumu + "\n\n" + yanitMetni;
            raporDosyasinaYaz(projeKoku, tamIcerik);
            return new AiAnalizSonucu(tumSenaryolarBasarili, saglayici, modelAdi, tamIcerik);
        } catch (Exception hata) {
            return new AiAnalizSonucu(
                    false,
                    saglayici,
                    modelAdi,
                    "Yapay zekâ API çağrısı başarısız oldu: " + hata.getMessage()
            );
        }
    }

    // قراءة الكود المصدري للاختبارات وتقارير Surefire والسجلات بشكل آمن للقراءة فقط
    public String projeBaglaminiTopla(Path projeKoku) throws IOException {
        StringBuilder baglam = new StringBuilder();
        baglam.append("=== PROJE GEREKSİNİMLERİ ===\n");
        baglam.append("Eczane Yönetim Sistemi (Java 17, Spring Boot, PostgreSQL, Thymeleaf, Spring Security, JUnit 5, Mockito, Selenium).\n");
        baglam.append("Veritabanı (15 tablo): ilaclar, stok_hareketleri, kullanicilar, roller, kategoriler, tedarikciler, ")
              .append("hastalar, doktorlar, receteler, recete_kalemleri, satislar, satis_kalemleri, siparisler, siparis_kalemleri, islem_kayitlari.\n");
        baglam.append("Roller: ADMIN (tam yetki + /kullanicilar/**, /islem-kayitlari/**), ")
              .append("ECZACI (ilaç CRUD, reçete, tedarikçi, sipariş, /ai-analiz/**), ")
              .append("PERSONEL (panel, ilaç listeleme/arama, stok artırma/azaltma, satış, hasta görüntüleme/ekleme, uyarılar).\n");
        baglam.append("Özellikler: Kullanıcı giriş/çıkış, rol yetkilendirme (yetkisiz erişimde 403 /yetkisiz), ilaç ekleme/güncelleme/silme/arama, ")
              .append("stok artırma/azaltma, stok hareketleri, kritik stok ve SKT uyarısı, reçete/satış, benzersiz barkod ve negatif stok engelleme.\n\n");

        Path testKlasoru = projeKoku.resolve("src/test/java");
        baglam.append("=== MEVCUT TEST DOSYALARI ===\n");
        if (Files.exists(testKlasoru)) {
            try (Stream<Path> dosyalar = Files.walk(testKlasoru)) {
                List<Path> javaTestleri = dosyalar
                        .filter(p -> p.toString().endsWith(".java"))
                        .sorted()
                        .toList();
                for (Path dosya : javaTestleri) {
                    baglam.append("--- ").append(projeKoku.relativize(dosya)).append(" ---\n");
                    String icerik = Files.readString(dosya, StandardCharsets.UTF_8);
                    baglam.append(icerik.length() > 3500 ? icerik.substring(0, 3500) + "\n...[kısaltıldı]\n" : icerik);
                    baglam.append("\n");
                }
            }
        } else {
            baglam.append("Test klasörü bulunamadı.\n");
        }

        Path raporKlasoru = projeKoku.resolve("target/surefire-reports");
        baglam.append("\n=== TEST SONUÇLARI VE HATA LOGLARI ===\n");
        if (Files.exists(raporKlasoru)) {
            try (Stream<Path> dosyalar = Files.list(raporKlasoru)) {
                List<Path> raporDosyalari = dosyalar
                        .filter(p -> p.getFileName().toString().endsWith(".txt")
                                || p.getFileName().toString().endsWith(".xml"))
                        .sorted()
                        .toList();
                if (raporDosyalari.isEmpty()) {
                    baglam.append("Henüz çalıştırılmış test raporu dosyası yok.\n");
                }
                for (Path dosya : raporDosyalari) {
                    String ad = dosya.getFileName().toString();
                    if (ad.endsWith(".txt")) {
                        baglam.append("--- ").append(ad).append(" ---\n");
                        String icerik = Files.readString(dosya, StandardCharsets.UTF_8);
                        baglam.append(icerik.length() > 2500 ? icerik.substring(0, 2500) + "\n...[kısaltıldı]\n" : icerik);
                        baglam.append("\n");
                    }
                }
            }
        } else {
            baglam.append("target/surefire-reports klasörü henüz oluşmamış.\n");
        }

        return baglam.toString();
    }

    // بناء موجه لتوليد سيناريوهات اختبار HTTP حقيقية بصيغة JSON لتشغيلها على البيئة المعزولة
    private String senaryoUretimIstemiOlustur(String projeBaglami) {
        return """
                Sen deneyimli bir Test Otomasyon Mühendisisin.
                Aşağıdaki Eczane Yönetim Sistemi bilgileri için izole bir Spring Boot test sunucusunda gerçekten çalıştırılacak 6 adet HTTP test senaryosu üret.
                Yanıtı YALNIZCA geçerli bir JSON dizisi olarak ver (ekstra açıklama yazma).

                Test sunucusunda hazır bulunan güvenli test verileri:
                - Kullanıcılar ve roller: ANONIM (girişsiz), PERSONEL, ECZACI, ADMIN
                - Mevcut örnek ilaç ID: {ILAC_ID} (barkod: 8699525010011, stokMiktari: 30, minimumStok: 10)
                - Mevcut kritik stoklu ilaç: barkod 8699525010022 (stokMiktari: 3, minimumStok: 15)
                - Mevcut hasta ID: {HASTA_ID}, doktor ID: {DOKTOR_ID}
                - Yeni benzersiz barkod üretmek için {BARKOD} yer tutucusunu kullanabilirsin.

                Desteklenen uç noktalar ve beklenen davranışlar:
                1. POST /giris (rol: ANONIM, parametreler: kullaniciAdi, sifre) -> hatalı girişte beklenenDurum: 302, beklenenYonlendirme: "/giris?hata", beklenenIcerik: "hatalı"
                2. GET /kullanicilar (rol: PERSONEL) -> yetkisiz erişimde beklenenDurum: 403, beklenenIcerik: "Yetkisiz"
                3. POST /ilaclar/yeni (rol: ECZACI, parametreler: ilacAdi, barkod, kategori, stokMiktari, minimumStok, sonKullanmaTarihi [yyyy-MM-dd], fiyat) -> başarıda beklenenDurum: 302, beklenenYonlendirme: "/ilaclar", beklenenIcerik: "eklendi"
                4. POST /ilaclar/yeni (rol: ECZACI, mevcut barkod 8699525010011 ile) -> beklenenDurum: 200, beklenenIcerik: "barkod"
                5. POST /stok/azalt (rol: ECZACI, parametreler: ilacId="{ILAC_ID}", miktar="999", aciklama="Test") -> beklenenDurum: 302, beklenenYonlendirme: "/stok", beklenenIcerik: "Yetersiz"
                6. GET /uyarilar (rol: ECZACI) -> beklenenDurum: 200, beklenenIcerik: "Kritik"

                JSON şeması (her eleman):
                {
                  "ad": "Kısa senaryo adı",
                  "rol": "ANONIM | PERSONEL | ECZACI | ADMIN",
                  "metot": "GET | POST",
                  "yol": "/...",
                  "parametreler": {"anahtar": "deger"},
                  "beklenenDurum": 200,
                  "beklenenYonlendirme": "",
                  "beklenenIcerik": "Sayfada aranacak Türkçe kelime"
                }

                Proje Bağlamı (özet):
                """ + projeBaglami;
    }

    // تحليل استجابة النموذج وتحويلها إلى قائمة سيناريوهات اختبارية بأمان
    public List<AiTestSenaryoCalistirici.AiTestSenaryosu> senaryolariAyristir(String yanitMetni) {
        if (yanitMetni == null || yanitMetni.isBlank()) {
            return Collections.emptyList();
        }
        String temiz = yanitMetni.trim();
        int bas = temiz.indexOf('[');
        int son = temiz.lastIndexOf(']');
        if (bas < 0 || son <= bas) {
            return Collections.emptyList();
        }
        String jsonDizi = temiz.substring(bas, son + 1);
        try {
            return jsonDonusturucu.readValue(
                    jsonDizi,
                    new TypeReference<List<AiTestSenaryoCalistirici.AiTestSenaryosu>>() {
                    });
        } catch (Exception hata) {
            return Collections.emptyList();
        }
    }

    private String yurutmeOzetiniMetneCevir(AiTestSenaryoCalistirici.TestOrtamYurutmeRaporu yurutme) {
        long basarili = yurutme.sonuclar().stream().filter(AiTestSenaryoCalistirici.SenaryoCalistirmaSonucu::basarili).count();
        long basarisiz = yurutme.sonuclar().size() - basarili;
        StringBuilder sb = new StringBuilder();
        sb.append("Toplam çalıştırılan AI senaryosu: ").append(yurutme.sonuclar().size())
          .append(" | Başarılı: ").append(basarili)
          .append(" | Başarısız: ").append(basarisiz)
          .append(" | Toplam Süre: ").append(yurutme.toplamSureMs()).append(" ms\n\n");
        for (AiTestSenaryoCalistirici.SenaryoCalistirmaSonucu s : yurutme.sonuclar()) {
            sb.append("- [").append(s.basarili() ? "BAŞARILI" : "BAŞARISIZ").append("] ")
              .append(s.ad()).append(" (").append(s.rol()).append(" ")
              .append(s.metot()).append(" ").append(s.yol()).append(") -> ")
              .append(s.aciklama()).append(" [").append(s.sureMs()).append(" ms]\n");
        }
        return sb.toString();
    }

    private String yurutmeTablosuOlustur(AiTestSenaryoCalistirici.TestOrtamYurutmeRaporu yurutme) {
        long basarili = yurutme.sonuclar().stream().filter(AiTestSenaryoCalistirici.SenaryoCalistirmaSonucu::basarili).count();
        long basarisiz = yurutme.sonuclar().size() - basarili;
        StringBuilder sb = new StringBuilder();
        sb.append("## AI Tarafından Üretilen ve İzole Test Ortamında Çalıştırılan Senaryolar\n\n");
        sb.append("- **Çalıştırılan Senaryo:** ").append(yurutme.sonuclar().size())
          .append(" | **Başarılı:** ").append(basarili)
          .append(" | **Başarısız:** ").append(basarisiz)
          .append(" | **Süre:** ").append(yurutme.toplamSureMs()).append(" ms\n\n");
        sb.append("| Senaryo | Rol | İstek | Sonuç | Detay |\n");
        sb.append("| :--- | :--- | :--- | :--- | :--- |\n");
        for (AiTestSenaryoCalistirici.SenaryoCalistirmaSonucu s : yurutme.sonuclar()) {
            sb.append("| ").append(s.ad())
              .append(" | ").append(s.rol())
              .append(" | `").append(s.metot()).append(" ").append(s.yol()).append("`")
              .append(" | ").append(s.basarili() ? "BAŞARILI" : "BAŞARISIZ")
              .append(" | ").append(s.aciklama()).append(" |\n");
        }
        return sb.toString();
    }

    // بناء موجه التحليل الشامل للنموذج اللغوي بناءً على نتائج التشغيل الفعلي والسجلات
    private String istemOlustur(String projeBaglami, String calistirmaOzeti, String uygulamaLoglari) {
        return """
                Sen deneyimli bir Yazılım Test Mühendisi ve Kalite Güvence Uzmanısın.
                Aşağıda Eczane Yönetim Sistemi projesinin gereksinimleri, mevcut test kodları, Surefire çıktı raporları,
                ayrıca AI Agent tarafından izole H2 test ortamında GERÇEKTEN ÇALIŞTIRILAN test senaryolarının sonuçları ve uygulama logları verilmiştir.
                Verileri yalnızca gerçekten gördüğün bilgilere dayanarak Türkçe olarak analiz et ve raporla.
                Raporunda şu 9 başlığı eksiksiz ve anlaşılır biçimde sun:
                1. Proje Gereksinimleri Analizi
                2. Gereksinimlere Göre Önerilen Test Senaryoları
                3. Mevcut Testlerin İncelenmesi
                4. Eksik Test Senaryoları
                5. Test Sonuçlarının Analizi (Çalıştırılan AI Senaryoları Dahil)
                6. Hata Kayıtlarının (Surefire ve Uygulama Loglarının) İncelenmesi
                7. Olası Yazılım Hataları ve Riskler
                8. Test Kapsamındaki Eksiklikler
                9. Test Sonuçlarının Anlaşılır Özeti

                === AI TARAFINDAN ÇALIŞTIRILAN TEST SONUÇLARI ===
                """ + calistirmaOzeti + """

                === İZOLE TEST ORTAMI UYGULAMA LOGLARI ===
                """ + uygulamaLoglari + """

                Proje Verileri:
                """ + projeBaglami;
    }

    // إرسال الطلب إلى مزود الذكاء الاصطناعي المحدد (Gemini أو OpenAI/Groq أو Ollama)
    private String modeleGonder(String istem) throws IOException, InterruptedException {
        String temizSaglayici = saglayici == null ? "gemini" : saglayici.trim().toLowerCase();

        if ("gemini".equals(temizSaglayici)) {
            String temelAdres = (ozelApiAdresi != null && !ozelApiAdresi.isBlank())
                    ? ozelApiAdresi.trim()
                    : "https://generativelanguage.googleapis.com/v1beta/models/" + modelAdi + ":generateContent";
            String tamAdres = temelAdres + "?key=" + apiAnahtari.trim();

            ObjectNode kok = jsonDonusturucu.createObjectNode();
            ArrayNode icerikler = kok.putArray("contents");
            ObjectNode icerik = icerikler.addObject();
            ArrayNode parcalar = icerik.putArray("parts");
            parcalar.addObject().put("text", istem);

            HttpRequest istek = HttpRequest.newBuilder()
                    .uri(URI.create(tamAdres))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonDonusturucu.writeValueAsString(kok)))
                    .build();

            HttpResponse<String> yanit = httpIstemcisi.send(istek, HttpResponse.BodyHandlers.ofString());
            if (yanit.statusCode() < 200 || yanit.statusCode() >= 300) {
                throw new IOException("Gemini API HTTP " + yanit.statusCode() + ": " + yanit.body());
            }
            JsonNode yanitJson = jsonDonusturucu.readTree(yanit.body());
            return yanitJson.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();
        }

        if ("ollama".equals(temizSaglayici)) {
            String adres = (ozelApiAdresi != null && !ozelApiAdresi.isBlank())
                    ? ozelApiAdresi.trim()
                    : "http://localhost:11434/api/generate";
            ObjectNode kok = jsonDonusturucu.createObjectNode();
            kok.put("model", modelAdi);
            kok.put("prompt", istem);
            kok.put("stream", false);

            HttpRequest istek = HttpRequest.newBuilder()
                    .uri(URI.create(adres))
                    .timeout(Duration.ofSeconds(120))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonDonusturucu.writeValueAsString(kok)))
                    .build();

            HttpResponse<String> yanit = httpIstemcisi.send(istek, HttpResponse.BodyHandlers.ofString());
            if (yanit.statusCode() < 200 || yanit.statusCode() >= 300) {
                throw new IOException("Ollama API HTTP " + yanit.statusCode() + ": " + yanit.body());
            }
            JsonNode yanitJson = jsonDonusturucu.readTree(yanit.body());
            return yanitJson.path("response").asText();
        }

        // OpenAI veya Groq uyumlu Chat Completions uç noktası
        String adres = (ozelApiAdresi != null && !ozelApiAdresi.isBlank())
                ? ozelApiAdresi.trim()
                : ("groq".equals(temizSaglayici)
                        ? "https://api.groq.com/openai/v1/chat/completions"
                        : "https://api.openai.com/v1/chat/completions");

        ObjectNode kok = jsonDonusturucu.createObjectNode();
        kok.put("model", modelAdi);
        ArrayNode mesajlar = kok.putArray("messages");
        mesajlar.addObject().put("role", "user").put("content", istem);

        HttpRequest istek = HttpRequest.newBuilder()
                .uri(URI.create(adres))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiAnahtari.trim())
                .POST(HttpRequest.BodyPublishers.ofString(jsonDonusturucu.writeValueAsString(kok)))
                .build();

        HttpResponse<String> yanit = httpIstemcisi.send(istek, HttpResponse.BodyHandlers.ofString());
        if (yanit.statusCode() < 200 || yanit.statusCode() >= 300) {
            throw new IOException("AI API HTTP " + yanit.statusCode() + ": " + yanit.body());
        }
        JsonNode yanitJson = jsonDonusturucu.readTree(yanit.body());
        return yanitJson.path("choices").path(0).path("message").path("content").asText();
    }

    // حفظ تقرير التحليل الناتج من الذكاء الاصطناعي في ملف Markdown
    private void raporDosyasinaYaz(Path projeKoku, String icerik) throws IOException {
        Path raporlarKlasoru = projeKoku.resolve("raporlar");
        Files.createDirectories(raporlarKlasoru);
        String zaman = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String tamRapor = "# Yapay Zekâ Test Ajanı Analiz Raporu\n\n"
                + "- **Tarih:** " + zaman + "\n"
                + "- **Sağlayıcı:** " + saglayici + "\n"
                + "- **Model:** " + modelAdi + "\n\n"
                + "---\n\n"
                + icerik + "\n";
        Files.writeString(raporlarKlasoru.resolve("ai-ajan-raporu.md"), tamRapor, StandardCharsets.UTF_8);
    }

    // قراءة آخر تقرير محفوظ للعرض في الواجهة
    public String kayitliRaporuOku(Path projeKoku) {
        Path raporDosyasi = projeKoku.resolve("raporlar/ai-ajan-raporu.md");
        if (!Files.exists(raporDosyasi)) {
            return null;
        }
        try {
            return Files.readString(raporDosyasi, StandardCharsets.UTF_8);
        } catch (IOException hata) {
            return null;
        }
    }

    // سجل يمثل نتيجة تحليل وكيل الذكاء الاصطناعي
    public record AiAnalizSonucu(boolean basarili, String saglayici, String model, String icerik) {
    }
}

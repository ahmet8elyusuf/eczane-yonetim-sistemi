package com.eczane.yapayzeka;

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
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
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

    public AiTestAjaniServisi(
            @Value("${eczane.ai.provider:gemini}") String saglayici,
            @Value("${eczane.ai.api-key:}") String apiAnahtari,
            @Value("${eczane.ai.model:gemini-3.5-flash-lite}") String modelAdi,
            @Value("${eczane.ai.api-url:}") String ozelApiAdresi) {
        System.setProperty("java.net.preferIPv4Stack", "true");
        this.httpIstemcisi = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        this.saglayici = saglayici;
        this.apiAnahtari = apiAnahtari;
        this.modelAdi = modelAdi;
        this.ozelApiAdresi = ozelApiAdresi;
    }

    // التحقق من توفر إعدادات الذكاء الاصطناعي الحقيقية دون أي محاكاة وهمية
    public boolean yapayZekaHazirMi() {
        if ("ollama".equalsIgnoreCase(saglayici)) {
            return true;
        }
        return apiAnahtari != null && !apiAnahtari.trim().isEmpty();
    }

    // تشغيل تحليل الذكاء الاصطناعي على ملفات المشروع وتقارير الاختبار وإرجاع النتيجة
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
            String istem = istemOlustur(projeBaglami);
            String yanitMetni = modeleGonder(istem);
            raporDosyasinaYaz(projeKoku, yanitMetni);
            return new AiAnalizSonucu(true, saglayici, modelAdi, yanitMetni);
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
        baglam.append("Eczane Yönetim Sistemi (Spring Boot, PostgreSQL, Thymeleaf, JUnit 5, Mockito, Selenium).\n");
        baglam.append("Özellikler: Kullanıcı girişi, ilaç ekleme/güncelleme/silme/arama, stok artırma/azaltma, ")
              .append("stok hareketleri, kritik stok uyarısı, son kullanma tarihi yaklaşan ilaçlar, ")
              .append("benzersiz barkod ve negatif stok engelleme.\n\n");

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

    // بناء موجه التحليل الشامل للنموذج اللغوي
    private String istemOlustur(String projeBaglami) {
        return """
                Sen deneyimli bir Yazılım Test Mühendisi ve Kalite Güvence Uzmanısın.
                Aşağıda bir Eczane Yönetim Sistemi projesinin gereksinimleri, mevcut test kodları ve test çıktı raporları verilmiştir.
                Verileri yalnızca gerçekten gördüğün bilgilere dayanarak Türkçe olarak analiz et ve raporla.
                Raporunda şu 9 başlığı eksiksiz ve anlaşılır biçimde sun:
                1. Proje Gereksinimleri Analizi
                2. Gereksinimlere Göre Önerilen Test Senaryoları
                3. Mevcut Testlerin İncelenmesi
                4. Eksik Test Senaryoları
                5. Test Sonuçlarının Analizi
                6. Hata Kayıtlarının (Logların) İncelenmesi
                7. Olası Yazılım Hataları ve Riskler
                8. Test Kapsamındaki Eksiklikler
                9. Test Sonuçlarının Anlaşılır Özeti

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

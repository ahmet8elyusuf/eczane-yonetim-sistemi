package com.eczane.birim;

import com.eczane.yapayzeka.AiTestAjaniServisi;
import java.nio.file.Paths;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

// اختبارات الوحدة لوكيل الذكاء الاصطناعي للتأكد من الصدق عند غياب مفتاح API
@Tag("birim")
class AiTestAjaniBirimTest {

    // التأكد من عدم تزييف نتائج الذكاء الاصطناعي عند عدم توفر مفتاح API
    @Test
    @DisplayName("API anahtarı yokken AI ajanı sahte rapor üretmemeli ve açık uyarı dönmelidir")
    void apiAnahtariYokkenDurustUyariDoner() {
        AiTestAjaniServisi ajan = new AiTestAjaniServisi("gemini", "", "gemini-3.5-flash-lite", "");

        assertThat(ajan.yapayZekaHazirMi()).isFalse();

        AiTestAjaniServisi.AiAnalizSonucu sonuc = ajan.analizCalistir(Paths.get("."));
        assertThat(sonuc.basarili()).isFalse();
        assertThat(sonuc.icerik()).contains("AI_API_KEY");
    }

    // التحقق من قراءة سياق المشروع والاختبارات بشكل آمن للقراءة فقط
    @Test
    @DisplayName("Proje bağlamı toplama mevcut gereksinim ve test dosyalarını okumalıdır")
    void projeBaglamiOkumaCalisir() throws Exception {
        AiTestAjaniServisi ajan = new AiTestAjaniServisi("gemini", "", "gemini-3.5-flash-lite", "");

        String baglam = ajan.projeBaglaminiTopla(Paths.get("."));

        assertThat(baglam).contains("PROJE GEREKSİNİMLERİ");
        assertThat(baglam).contains("MEVCUT TEST DOSYALARI");
    }
}

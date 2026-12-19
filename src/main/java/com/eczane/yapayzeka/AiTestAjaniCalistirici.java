package com.eczane.yapayzeka;

import com.eczane.yapilandirma.OrtamYukleyici;
import java.nio.file.Paths;

// برنامج مستقل لتشغيل وكيل الاختبار بالذكاء الاصطناعي من سطر الأوامر أو خط أنابيب CI/CD
public class AiTestAjaniCalistirici {

    // نقطة التشغيل المستقلة لتحليل الاختبارات وتوليد التقرير
    public static void main(String[] args) {
        OrtamYukleyici.yukle();

        String saglayici = degerOku("AI_PROVIDER", "gemini");
        String apiAnahtari = degerOku("AI_API_KEY", "");
        String model = degerOku("AI_MODEL", "gemini-3.5-flash-lite");
        String apiAdresi = degerOku("AI_API_URL", "");

        AiTestAjaniServisi servis = new AiTestAjaniServisi(saglayici, apiAnahtari, model, apiAdresi);
        AiTestAjaniServisi.AiAnalizSonucu sonuc = servis.analizCalistir(Paths.get("."));

        System.out.println("=== YAPAY ZEKÂ TEST AJANI ===");
        System.out.println("Sağlayıcı: " + sonuc.saglayici() + " | Model: " + sonuc.model());
        System.out.println("Durum: " + (sonuc.basarili() ? "BAŞARILI" : "ÇALIŞTIRILAMADI"));
        System.out.println(sonuc.icerik());

        if (!sonuc.basarili()) {
            System.exit(1);
        }
    }

    private static String degerOku(String anahtar, String varsayilan) {
        String ortamDegeri = System.getenv(anahtar);
        if (ortamDegeri != null && !ortamDegeri.isBlank()) {
            return ortamDegeri;
        }
        String sistemDegeri = System.getProperty(anahtar);
        if (sistemDegeri != null && !sistemDegeri.isBlank()) {
            return sistemDegeri;
        }
        return varsayilan;
    }
}

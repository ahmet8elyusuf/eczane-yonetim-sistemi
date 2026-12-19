package com.eczane.yapilandirma;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

// فئة مساعدة لقراءة متغيرات البيئة من ملف .env المحلي دون إضافات خارجية
public final class OrtamYukleyici {

    private OrtamYukleyici() {
    }

    // دالة تقوم بتحميل القيم من ملف .env إلى خصائص النظام إذا لم تكن موجودة مسبقاً
    public static void yukle() {
        Path dosyaYolu = Paths.get(".env");
        if (!Files.exists(dosyaYolu)) {
            return;
        }
        try {
            List<String> satirlar = Files.readAllLines(dosyaYolu, StandardCharsets.UTF_8);
            for (String satir : satirlar) {
                String temizSatir = satir.trim();
                if (temizSatir.isEmpty() || temizSatir.startsWith("#")) {
                    continue;
                }
                int esittirIndeksi = temizSatir.indexOf('=');
                if (esittirIndeksi <= 0) {
                    continue;
                }
                String anahtar = temizSatir.substring(0, esittirIndeksi).trim();
                String deger = temizSatir.substring(esittirIndeksi + 1).trim();
                if ((deger.startsWith("\"") && deger.endsWith("\""))
                        || (deger.startsWith("'") && deger.endsWith("'"))) {
                    deger = deger.substring(1, deger.length() - 1);
                }
                // لا يتم الكتابة فوق متغيرات البيئة الحقيقية الموجودة في النظام
                if (System.getenv(anahtar) == null && System.getProperty(anahtar) == null && !deger.isEmpty()) {
                    System.setProperty(anahtar, deger);
                }
            }
        } catch (IOException hata) {
            System.err.println(".env dosyası okunamadı: " + hata.getMessage());
        }
    }
}

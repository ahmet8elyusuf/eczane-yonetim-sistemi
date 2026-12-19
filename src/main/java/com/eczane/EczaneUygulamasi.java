package com.eczane;

import com.eczane.yapilandirma.OrtamYukleyici;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// نقطة البداية الرئيسية لتطبيق نظام إدارة الصيدلية
@SpringBootApplication
public class EczaneUygulamasi {

    // الدالة الرئيسية لتشغيل تطبيق Spring Boot بعد تحميل ملف البيئة
    public static void main(String[] args) {
        OrtamYukleyici.yukle();
        SpringApplication.run(EczaneUygulamasi.class, args);
    }
}

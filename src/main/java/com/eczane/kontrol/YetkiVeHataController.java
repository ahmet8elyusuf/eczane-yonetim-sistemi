package com.eczane.kontrol;

import com.eczane.servis.IlacServisi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// وحدة التحكم المسؤولة عن صفحة رفض الصلاحية وصفحة التنبيهات الموحدة
@Controller
public class YetkiVeHataController {

    private final IlacServisi ilacServisi;

    public YetkiVeHataController(IlacServisi ilacServisi) {
        this.ilacServisi = ilacServisi;
    }

    // عرض صفحة خطأ عدم توفر الصلاحية
    @GetMapping("/yetkisiz")
    public String yetkisizSayfasi() {
        return "yetkisiz";
    }

    // عرض شاشة التنبيهات المفصلة للمخزون الحرج وتواريخ الانتهاء
    @GetMapping("/uyarilar")
    public String uyarilarSayfasi(Model model) {
        model.addAttribute("kritikIlaclar", ilacServisi.kritikStokIlaclariniGetir());
        model.addAttribute("sktYaklasanIlaclar",
                ilacServisi.sonKullanmaYaklasanIlaclariGetir(IlacServisi.VARSAYILAN_SKT_GUN_SINIRI));
        model.addAttribute("sktGunSiniri", IlacServisi.VARSAYILAN_SKT_GUN_SINIRI);
        return "uyarilar";
    }
}

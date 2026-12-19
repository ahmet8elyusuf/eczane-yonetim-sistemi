package com.eczane.kontrol;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

// وحدة التحكم المسؤولة عن صفحة تسجيل الدخول
@Controller
public class GirisController {

    // عرض صفحة تسجيل الدخول مع رسائل الخطأ أو تسجيل الخروج
    @GetMapping("/giris")
    public String girisSayfasi(@RequestParam(value = "hata", required = false) String hata,
                               @RequestParam(value = "cikis", required = false) String cikis,
                               Model model) {
        if (hata != null) {
            model.addAttribute("hataMesaji", "Kullanıcı adı veya şifre hatalı.");
        }
        if (cikis != null) {
            model.addAttribute("bilgiMesaji", "Başarıyla çıkış yaptınız.");
        }
        return "giris";
    }
}

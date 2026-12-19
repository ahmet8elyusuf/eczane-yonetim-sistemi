package com.eczane.kontrol;

import com.eczane.yapayzeka.AiTestAjaniServisi;
import java.nio.file.Paths;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// وحدة التحكم المسؤولة عن عرض وتشغيل وكيل الاختبار بالذكاء الاصطناعي بأمان
@Controller
@RequestMapping("/ai-analiz")
public class AiAnalizController {

    private final AiTestAjaniServisi aiTestAjaniServisi;

    public AiAnalizController(AiTestAjaniServisi aiTestAjaniServisi) {
        this.aiTestAjaniServisi = aiTestAjaniServisi;
    }

    // عرض حالة وكيل الذكاء الاصطناعي وآخر تقرير محفوظ
    @GetMapping
    public String aiAnalizSayfasi(Model model) {
        model.addAttribute("yapayZekaHazir", aiTestAjaniServisi.yapayZekaHazirMi());
        model.addAttribute("kayitliRapor", aiTestAjaniServisi.kayitliRaporuOku(Paths.get(".")));
        return "ai-analiz";
    }

    // تشغيل تحليل الذكاء الاصطناعي على تقارير الاختبار والملفات دون المساس بقاعدة البيانات
    @PostMapping("/calistir")
    public String analizCalistir(RedirectAttributes yonlendirmeBilgisi) {
        AiTestAjaniServisi.AiAnalizSonucu sonuc = aiTestAjaniServisi.analizCalistir(Paths.get("."));
        if (sonuc.basarili()) {
            yonlendirmeBilgisi.addFlashAttribute("basariMesaji",
                    "Yapay zekâ test analizi başarıyla tamamlandı ve rapor güncellendi.");
        } else {
            yonlendirmeBilgisi.addFlashAttribute("hataMesaji", sonuc.icerik());
        }
        return "redirect:/ai-analiz";
    }
}

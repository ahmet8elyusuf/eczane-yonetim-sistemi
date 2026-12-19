package com.eczane.kontrol;

import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.servis.IlacServisi;
import com.eczane.varlik.Ilac;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// وحدة التحكم المسؤولة عن عمليات عرض وإضافة وتعديل وحذف والبحث عن الأدوية
@Controller
@RequestMapping("/ilaclar")
public class IlacController {

    private final IlacServisi ilacServisi;

    public IlacController(IlacServisi ilacServisi) {
        this.ilacServisi = ilacServisi;
    }

    // عرض قائمة الأدوية مع دعم البحث النصي
    @GetMapping
    public String ilaclariListele(@RequestParam(value = "arama", required = false) String arama, Model model) {
        List<Ilac> ilaclar = ilacServisi.ilacAra(arama);
        model.addAttribute("ilaclar", ilaclar);
        model.addAttribute("arama", arama != null ? arama : "");
        model.addAttribute("sktGunSiniri", IlacServisi.VARSAYILAN_SKT_GUN_SINIRI);
        return "ilaclar";
    }

    // عرض نموذج إضافة دواء جديد
    @GetMapping("/yeni")
    public String yeniIlacFormu(Model model) {
        model.addAttribute("ilac", new Ilac());
        model.addAttribute("duzenlemeModu", false);
        return "ilac-form";
    }

    // حفظ دواء جديد بعد التحقق من صحة الحقول وقواعد العمل
    @PostMapping("/yeni")
    public String ilacEkle(@Valid @ModelAttribute("ilac") Ilac ilac,
                           BindingResult dogrulamaSonucu,
                           Model model,
                           RedirectAttributes yonlendirmeBilgisi) {
        if (dogrulamaSonucu.hasErrors()) {
            model.addAttribute("duzenlemeModu", false);
            return "ilac-form";
        }
        try {
            ilacServisi.ilacEkle(ilac);
            yonlendirmeBilgisi.addFlashAttribute("basariMesaji", "İlaç başarıyla eklendi.");
            return "redirect:/ilaclar";
        } catch (IsKuraliIstisnasi hata) {
            model.addAttribute("duzenlemeModu", false);
            model.addAttribute("hataMesaji", hata.getMessage());
            return "ilac-form";
        }
    }

    // عرض نموذج تعديل دواء موجود
    @GetMapping("/duzenle/{id}")
    public String duzenlemeFormu(@PathVariable Long id,
                                 Model model,
                                 RedirectAttributes yonlendirmeBilgisi) {
        try {
            Ilac ilac = ilacServisi.ilacGetir(id);
            model.addAttribute("ilac", ilac);
            model.addAttribute("duzenlemeModu", true);
            return "ilac-form";
        } catch (IsKuraliIstisnasi hata) {
            yonlendirmeBilgisi.addFlashAttribute("hataMesaji", hata.getMessage());
            return "redirect:/ilaclar";
        }
    }

    // حفظ تعديلات الدواء في قاعدة البيانات
    @PostMapping("/duzenle/{id}")
    public String ilacGuncelle(@PathVariable Long id,
                               @Valid @ModelAttribute("ilac") Ilac ilac,
                               BindingResult dogrulamaSonucu,
                               Model model,
                               RedirectAttributes yonlendirmeBilgisi) {
        if (dogrulamaSonucu.hasErrors()) {
            ilac.setId(id);
            model.addAttribute("duzenlemeModu", true);
            return "ilac-form";
        }
        try {
            ilacServisi.ilacGuncelle(id, ilac);
            yonlendirmeBilgisi.addFlashAttribute("basariMesaji", "İlaç bilgileri başarıyla güncellendi.");
            return "redirect:/ilaclar";
        } catch (IsKuraliIstisnasi hata) {
            ilac.setId(id);
            model.addAttribute("duzenlemeModu", true);
            model.addAttribute("hataMesaji", hata.getMessage());
            return "ilac-form";
        }
    }

    // حذف دواء محدد من النظام
    @PostMapping("/sil/{id}")
    public String ilacSil(@PathVariable Long id, RedirectAttributes yonlendirmeBilgisi) {
        try {
            ilacServisi.ilacSil(id);
            yonlendirmeBilgisi.addFlashAttribute("basariMesaji", "İlaç başarıyla silindi.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirmeBilgisi.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/ilaclar";
    }
}

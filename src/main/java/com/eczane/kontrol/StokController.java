package com.eczane.kontrol;

import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.servis.IlacServisi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// وحدة التحكم المسؤولة عن زيادة وإنقاص المخزون وعرض سجل الحركات
@Controller
@RequestMapping("/stok")
public class StokController {

    private final IlacServisi ilacServisi;

    public StokController(IlacServisi ilacServisi) {
        this.ilacServisi = ilacServisi;
    }

    // عرض صفحة إدارة المخزون وسجل الحركات
    @GetMapping
    public String stokSayfasi(Model model) {
        model.addAttribute("ilaclar", ilacServisi.tumIlaclariGetir());
        model.addAttribute("hareketler", ilacServisi.tumStokHareketleriniGetir());
        return "stok";
    }

    // زيادة مخزون دواء محدد
    @PostMapping("/artir")
    public String stokArtir(@RequestParam("ilacId") Long ilacId,
                            @RequestParam("miktar") int miktar,
                            @RequestParam(value = "aciklama", required = false) String aciklama,
                            RedirectAttributes yonlendirmeBilgisi) {
        try {
            ilacServisi.stokArtir(ilacId, miktar, aciklama);
            yonlendirmeBilgisi.addFlashAttribute("basariMesaji", "Stok başarıyla artırıldı.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirmeBilgisi.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/stok";
    }

    // إنقاص مخزون دواء محدد مع التحقق من كفاية المخزون
    @PostMapping("/azalt")
    public String stokAzalt(@RequestParam("ilacId") Long ilacId,
                            @RequestParam("miktar") int miktar,
                            @RequestParam(value = "aciklama", required = false) String aciklama,
                            RedirectAttributes yonlendirmeBilgisi) {
        try {
            ilacServisi.stokAzalt(ilacId, miktar, aciklama);
            yonlendirmeBilgisi.addFlashAttribute("basariMesaji", "Stok başarıyla azaltıldı.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirmeBilgisi.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/stok";
    }
}

package com.eczane.kontrol;

import com.eczane.servis.IlacServisi;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.StokHareketi;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// وحدة التحكم الخاصة بلوحة القيادة الرئيسية وعرض التنبيهات
@Controller
public class PanelController {

    private final IlacServisi ilacServisi;

    public PanelController(IlacServisi ilacServisi) {
        this.ilacServisi = ilacServisi;
    }

    // إعادة التوجيه من المسار الرئيسي إلى لوحة التحكم
    @GetMapping("/")
    public String anaSayfa() {
        return "redirect:/panel";
    }

    // تجهيز الإحصائيات والتنبيهات الحرجة لعرضها في لوحة التحكم
    @GetMapping("/panel")
    public String panelSayfasi(Model model) {
        List<Ilac> tumIlaclar = ilacServisi.tumIlaclariGetir();
        List<Ilac> kritikIlaclar = ilacServisi.kritikStokIlaclariniGetir();
        List<Ilac> sktYaklasanIlaclar = ilacServisi.sonKullanmaYaklasanIlaclariGetir(
                IlacServisi.VARSAYILAN_SKT_GUN_SINIRI);
        List<StokHareketi> sonHareketler = ilacServisi.tumStokHareketleriniGetir();

        int toplamStok = tumIlaclar.stream()
                .mapToInt(ilac -> ilac.getStokMiktari() != null ? ilac.getStokMiktari() : 0)
                .sum();

        model.addAttribute("toplamIlacCesidi", tumIlaclar.size());
        model.addAttribute("toplamStokAdedi", toplamStok);
        model.addAttribute("kritikIlaclar", kritikIlaclar);
        model.addAttribute("sktYaklasanIlaclar", sktYaklasanIlaclar);
        model.addAttribute("sonHareketler", sonHareketler.stream().limit(6).toList());
        model.addAttribute("sktGunSiniri", IlacServisi.VARSAYILAN_SKT_GUN_SINIRI);
        return "panel";
    }
}

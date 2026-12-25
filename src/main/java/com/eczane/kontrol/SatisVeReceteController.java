package com.eczane.kontrol;

import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.servis.IlacServisi;
import com.eczane.servis.IslemKaydiServisi;
import com.eczane.servis.SatisVeReceteServisi;
import com.eczane.servis.YonetimServisi;
import com.eczane.varlik.Recete;
import com.eczane.varlik.Satis;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// وحدة التحكم المسؤولة عن شاشات الوصفات الطبية والمبيعات
@Controller
public class SatisVeReceteController {

    private final SatisVeReceteServisi satisVeReceteServisi;
    private final YonetimServisi yonetimServisi;
    private final IlacServisi ilacServisi;
    private final IslemKaydiServisi islemKaydiServisi;

    public SatisVeReceteController(SatisVeReceteServisi satisVeReceteServisi,
                                   YonetimServisi yonetimServisi,
                                   IlacServisi ilacServisi,
                                   IslemKaydiServisi islemKaydiServisi) {
        this.satisVeReceteServisi = satisVeReceteServisi;
        this.yonetimServisi = yonetimServisi;
        this.ilacServisi = ilacServisi;
        this.islemKaydiServisi = islemKaydiServisi;
    }

    // --- الوصفات الطبية ---
    @GetMapping("/receteler")
    public String recetelerSayfasi(Model model) {
        model.addAttribute("receteler", satisVeReceteServisi.tumReceteleriGetir());
        return "receteler";
    }

    @GetMapping("/receteler/yeni")
    public String yeniReceteFormu(Model model) {
        model.addAttribute("hastalar", yonetimServisi.hastaAra(null));
        model.addAttribute("doktorlar", yonetimServisi.tumDoktorlariGetir());
        model.addAttribute("ilaclar", ilacServisi.tumIlaclariGetir());
        return "recete-form";
    }

    @PostMapping("/receteler/yeni")
    public String receteOlustur(@RequestParam("receteNo") String receteNo,
                                @RequestParam("hastaId") Long hastaId,
                                @RequestParam("doktorId") Long doktorId,
                                @RequestParam("ilacId") Long ilacId,
                                @RequestParam("miktar") int miktar,
                                @RequestParam(value = "kullanimTalimati", required = false) String kullanimTalimati,
                                @RequestParam(value = "aciklama", required = false) String aciklama,
                                RedirectAttributes yonlendirme) {
        try {
            Recete recete = satisVeReceteServisi.receteOlustur(
                    receteNo, hastaId, doktorId, ilacId, miktar, kullanimTalimati, aciklama);
            islemKaydiServisi.kaydet("RECETE_OLUSTUR", "Reçete oluşturuldu: " + recete.getReceteNo());
            yonlendirme.addFlashAttribute("basariMesaji", "Reçete başarıyla oluşturuldu.");
            return "redirect:/receteler";
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
            return "redirect:/receteler/yeni";
        }
    }

    // --- المبيعات ---
    @GetMapping("/satislar")
    public String satislarSayfasi(Model model) {
        model.addAttribute("satislar", satisVeReceteServisi.tumSatislariGetir());
        return "satislar";
    }

    @GetMapping("/satislar/yeni")
    public String yeniSatisFormu(Model model) {
        model.addAttribute("ilaclar", ilacServisi.tumIlaclariGetir());
        model.addAttribute("hastalar", yonetimServisi.hastaAra(null));
        model.addAttribute("receteler", satisVeReceteServisi.tumReceteleriGetir());
        return "satis-form";
    }

    @PostMapping("/satislar/yeni")
    public String satisYap(@RequestParam("satisNo") String satisNo,
                           @RequestParam("ilacId") Long ilacId,
                           @RequestParam("miktar") int miktar,
                           @RequestParam(value = "hastaId", required = false) Long hastaId,
                           @RequestParam(value = "receteId", required = false) Long receteId,
                           @RequestParam(value = "odemeTuru", defaultValue = "NAKIT") String odemeTuru,
                           Principal aktifKullanici,
                           RedirectAttributes yonlendirme) {
        try {
            String kullaniciAdi = aktifKullanici != null ? aktifKullanici.getName() : "sistem";
            Satis satis = satisVeReceteServisi.satisYap(
                    satisNo, ilacId, miktar, hastaId, receteId, kullaniciAdi, odemeTuru);
            islemKaydiServisi.kaydet("SATIS_YAP", "Satış tamamlandı: " + satis.getSatisNo());
            yonlendirme.addFlashAttribute("basariMesaji", "Satış başarıyla kaydedildi ve stok güncellendi.");
            return "redirect:/satislar";
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
            return "redirect:/satislar/yeni";
        }
    }
}

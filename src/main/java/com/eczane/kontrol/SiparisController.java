package com.eczane.kontrol;

import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.servis.IlacServisi;
import com.eczane.servis.IslemKaydiServisi;
import com.eczane.servis.SiparisServisi;
import com.eczane.servis.YonetimServisi;
import com.eczane.varlik.Siparis;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// وحدة التحكم المسؤولة عن طلبات الشراء من الموردين واستلامها
@Controller
@RequestMapping("/siparisler")
public class SiparisController {

    private final SiparisServisi siparisServisi;
    private final YonetimServisi yonetimServisi;
    private final IlacServisi ilacServisi;
    private final IslemKaydiServisi islemKaydiServisi;

    public SiparisController(SiparisServisi siparisServisi,
                             YonetimServisi yonetimServisi,
                             IlacServisi ilacServisi,
                             IslemKaydiServisi islemKaydiServisi) {
        this.siparisServisi = siparisServisi;
        this.yonetimServisi = yonetimServisi;
        this.ilacServisi = ilacServisi;
        this.islemKaydiServisi = islemKaydiServisi;
    }

    @GetMapping
    public String siparislerSayfasi(Model model) {
        model.addAttribute("siparisler", siparisServisi.tumSiparisleriGetir());
        model.addAttribute("tedarikciler", yonetimServisi.tumTedarikcileriGetir());
        model.addAttribute("ilaclar", ilacServisi.tumIlaclariGetir());
        return "siparisler";
    }

    @PostMapping("/yeni")
    public String siparisOlustur(@RequestParam("siparisNo") String siparisNo,
                                 @RequestParam("tedarikciId") Long tedarikciId,
                                 @RequestParam("ilacId") Long ilacId,
                                 @RequestParam("miktar") int miktar,
                                 @RequestParam("birimMaliyet") BigDecimal birimMaliyet,
                                 @RequestParam(value = "aciklama", required = false) String aciklama,
                                 RedirectAttributes yonlendirme) {
        try {
            Siparis siparis = siparisServisi.siparisOlustur(
                    siparisNo, tedarikciId, ilacId, miktar, birimMaliyet, aciklama);
            islemKaydiServisi.kaydet("SIPARIS_OLUSTUR", "Sipariş oluşturuldu: " + siparis.getSiparisNo());
            yonlendirme.addFlashAttribute("basariMesaji", "Sipariş başarıyla oluşturuldu.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/siparisler";
    }

    @PostMapping("/teslim/{id}")
    public String siparisTeslimAl(@PathVariable Long id, RedirectAttributes yonlendirme) {
        try {
            Siparis siparis = siparisServisi.siparisiTeslimAl(id);
            islemKaydiServisi.kaydet("SIPARIS_TESLIM", "Sipariş teslim alındı: " + siparis.getSiparisNo());
            yonlendirme.addFlashAttribute("basariMesaji", "Sipariş teslim alındı ve stoklar artırıldı.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/siparisler";
    }
}

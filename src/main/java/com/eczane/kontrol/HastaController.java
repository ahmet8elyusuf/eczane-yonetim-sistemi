package com.eczane.kontrol;

import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.servis.IslemKaydiServisi;
import com.eczane.servis.YonetimServisi;
import com.eczane.varlik.Hasta;
import jakarta.validation.Valid;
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

// وحدة التحكم لإدارة بيانات المرضى والبحث عنهم
@Controller
@RequestMapping("/hastalar")
public class HastaController {

    private final YonetimServisi yonetimServisi;
    private final IslemKaydiServisi islemKaydiServisi;

    public HastaController(YonetimServisi yonetimServisi, IslemKaydiServisi islemKaydiServisi) {
        this.yonetimServisi = yonetimServisi;
        this.islemKaydiServisi = islemKaydiServisi;
    }

    @GetMapping
    public String hastalariListele(@RequestParam(value = "arama", required = false) String arama, Model model) {
        model.addAttribute("hastalar", yonetimServisi.hastaAra(arama));
        model.addAttribute("arama", arama != null ? arama : "");
        return "hastalar";
    }

    @GetMapping("/yeni")
    public String yeniHastaFormu(Model model) {
        model.addAttribute("hasta", new Hasta());
        model.addAttribute("duzenlemeModu", false);
        return "hasta-form";
    }

    @PostMapping("/yeni")
    public String hastaEkle(@Valid @ModelAttribute("hasta") Hasta hasta,
                            BindingResult sonuc,
                            Model model,
                            RedirectAttributes yonlendirme) {
        if (sonuc.hasErrors()) {
            model.addAttribute("duzenlemeModu", false);
            return "hasta-form";
        }
        try {
            Hasta kayitli = yonetimServisi.hastaEkle(hasta);
            islemKaydiServisi.kaydet("HASTA_EKLE", "Hasta eklendi: " + kayitli.getAdSoyad());
            yonlendirme.addFlashAttribute("basariMesaji", "Hasta başarıyla eklendi.");
            return "redirect:/hastalar";
        } catch (IsKuraliIstisnasi hata) {
            model.addAttribute("duzenlemeModu", false);
            model.addAttribute("hataMesaji", hata.getMessage());
            return "hasta-form";
        }
    }

    @GetMapping("/duzenle/{id}")
    public String duzenlemeFormu(@PathVariable Long id, Model model, RedirectAttributes yonlendirme) {
        try {
            model.addAttribute("hasta", yonetimServisi.hastaGetir(id));
            model.addAttribute("duzenlemeModu", true);
            return "hasta-form";
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
            return "redirect:/hastalar";
        }
    }

    @PostMapping("/duzenle/{id}")
    public String hastaGuncelle(@PathVariable Long id,
                                @Valid @ModelAttribute("hasta") Hasta hasta,
                                BindingResult sonuc,
                                Model model,
                                RedirectAttributes yonlendirme) {
        if (sonuc.hasErrors()) {
            hasta.setId(id);
            model.addAttribute("duzenlemeModu", true);
            return "hasta-form";
        }
        try {
            Hasta guncel = yonetimServisi.hastaGuncelle(id, hasta);
            islemKaydiServisi.kaydet("HASTA_GUNCELLE", "Hasta güncellendi: " + guncel.getAdSoyad());
            yonlendirme.addFlashAttribute("basariMesaji", "Hasta bilgileri güncellendi.");
            return "redirect:/hastalar";
        } catch (IsKuraliIstisnasi hata) {
            hasta.setId(id);
            model.addAttribute("duzenlemeModu", true);
            model.addAttribute("hataMesaji", hata.getMessage());
            return "hasta-form";
        }
    }

    @PostMapping("/sil/{id}")
    public String hastaSil(@PathVariable Long id, RedirectAttributes yonlendirme) {
        try {
            yonetimServisi.hastaSil(id);
            islemKaydiServisi.kaydet("HASTA_SIL", "Hasta silindi. ID: " + id);
            yonlendirme.addFlashAttribute("basariMesaji", "Hasta kaydı silindi.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/hastalar";
    }
}

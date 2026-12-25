package com.eczane.kontrol;

import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.servis.IslemKaydiServisi;
import com.eczane.servis.YonetimServisi;
import com.eczane.varlik.Kullanici;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// وحدة التحكم الإدارية لإدارة المستخدمين والأدوار وسجلات العمليات (متاحة لـ ADMIN فقط)
@Controller
public class YonetimController {

    private final YonetimServisi yonetimServisi;
    private final IslemKaydiServisi islemKaydiServisi;

    public YonetimController(YonetimServisi yonetimServisi, IslemKaydiServisi islemKaydiServisi) {
        this.yonetimServisi = yonetimServisi;
        this.islemKaydiServisi = islemKaydiServisi;
    }

    @GetMapping("/kullanicilar")
    public String kullanicilarSayfasi(Model model) {
        model.addAttribute("kullanicilar", yonetimServisi.tumKullanicilariGetir());
        model.addAttribute("roller", yonetimServisi.tumRolleriGetir());
        return "kullanicilar";
    }

    @PostMapping("/kullanicilar/ekle")
    public String kullaniciEkle(@RequestParam("kullaniciAdi") String kullaniciAdi,
                                @RequestParam("sifre") String sifre,
                                @RequestParam("rol") String rol,
                                RedirectAttributes yonlendirme) {
        try {
            Kullanici yeni = yonetimServisi.kullaniciEkle(kullaniciAdi, sifre, rol);
            islemKaydiServisi.kaydet("KULLANICI_EKLE",
                    "Kullanıcı eklendi: " + yeni.getKullaniciAdi() + " (" + yeni.getRol() + ")");
            yonlendirme.addFlashAttribute("basariMesaji", "Kullanıcı başarıyla eklendi.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/kullanicilar";
    }

    @PostMapping("/kullanicilar/sil/{id}")
    public String kullaniciSil(@PathVariable Long id, RedirectAttributes yonlendirme) {
        try {
            yonetimServisi.kullaniciSil(id);
            islemKaydiServisi.kaydet("KULLANICI_SIL", "Kullanıcı silindi. ID: " + id);
            yonlendirme.addFlashAttribute("basariMesaji", "Kullanıcı silindi.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/kullanicilar";
    }

    @GetMapping("/islem-kayitlari")
    public String islemKayitlariSayfasi(Model model) {
        model.addAttribute("kayitlar", islemKaydiServisi.tumKayitlariGetir());
        return "islem-kayitlari";
    }
}

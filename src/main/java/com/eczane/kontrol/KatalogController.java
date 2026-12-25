package com.eczane.kontrol;

import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.servis.IslemKaydiServisi;
import com.eczane.servis.YonetimServisi;
import com.eczane.varlik.Doktor;
import com.eczane.varlik.Kategori;
import com.eczane.varlik.Tedarikci;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// وحدة التحكم لإدارة التصنيفات والموردين والأطباء
@Controller
public class KatalogController {

    private final YonetimServisi yonetimServisi;
    private final IslemKaydiServisi islemKaydiServisi;

    public KatalogController(YonetimServisi yonetimServisi, IslemKaydiServisi islemKaydiServisi) {
        this.yonetimServisi = yonetimServisi;
        this.islemKaydiServisi = islemKaydiServisi;
    }

    // --- التصنيفات ---
    @GetMapping("/kategoriler")
    public String kategorilerSayfasi(Model model) {
        model.addAttribute("kategoriler", yonetimServisi.tumKategorileriGetir());
        if (!model.containsAttribute("yeniKategori")) {
            model.addAttribute("yeniKategori", new Kategori());
        }
        return "kategoriler";
    }

    @PostMapping("/kategoriler/ekle")
    public String kategoriEkle(@Valid @ModelAttribute("yeniKategori") Kategori kategori,
                               BindingResult sonuc,
                               Model model,
                               RedirectAttributes yonlendirme) {
        if (sonuc.hasErrors()) {
            model.addAttribute("kategoriler", yonetimServisi.tumKategorileriGetir());
            return "kategoriler";
        }
        try {
            Kategori kayitli = yonetimServisi.kategoriEkle(kategori);
            islemKaydiServisi.kaydet("KATEGORI_EKLE", "Kategori eklendi: " + kayitli.getKategoriAdi());
            yonlendirme.addFlashAttribute("basariMesaji", "Kategori başarıyla eklendi.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/kategoriler";
    }

    @PostMapping("/kategoriler/sil/{id}")
    public String kategoriSil(@PathVariable Long id, RedirectAttributes yonlendirme) {
        try {
            yonetimServisi.kategoriSil(id);
            islemKaydiServisi.kaydet("KATEGORI_SIL", "Kategori silindi. ID: " + id);
            yonlendirme.addFlashAttribute("basariMesaji", "Kategori silindi.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/kategoriler";
    }

    // --- الموردون ---
    @GetMapping("/tedarikciler")
    public String tedarikcilerSayfasi(Model model) {
        model.addAttribute("tedarikciler", yonetimServisi.tumTedarikcileriGetir());
        if (!model.containsAttribute("yeniTedarikci")) {
            model.addAttribute("yeniTedarikci", new Tedarikci());
        }
        return "tedarikciler";
    }

    @PostMapping("/tedarikciler/ekle")
    public String tedarikciEkle(@Valid @ModelAttribute("yeniTedarikci") Tedarikci tedarikci,
                                BindingResult sonuc,
                                Model model,
                                RedirectAttributes yonlendirme) {
        if (sonuc.hasErrors()) {
            model.addAttribute("tedarikciler", yonetimServisi.tumTedarikcileriGetir());
            return "tedarikciler";
        }
        try {
            Tedarikci kayitli = yonetimServisi.tedarikciEkle(tedarikci);
            islemKaydiServisi.kaydet("TEDARIKCI_EKLE", "Tedarikçi eklendi: " + kayitli.getTedarikciAdi());
            yonlendirme.addFlashAttribute("basariMesaji", "Tedarikçi başarıyla eklendi.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/tedarikciler";
    }

    @PostMapping("/tedarikciler/sil/{id}")
    public String tedarikciSil(@PathVariable Long id, RedirectAttributes yonlendirme) {
        try {
            yonetimServisi.tedarikciSil(id);
            islemKaydiServisi.kaydet("TEDARIKCI_SIL", "Tedarikçi silindi. ID: " + id);
            yonlendirme.addFlashAttribute("basariMesaji", "Tedarikçi silindi.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/tedarikciler";
    }

    // --- الأطباء ---
    @GetMapping("/doktorlar")
    public String doktorlarSayfasi(Model model) {
        model.addAttribute("doktorlar", yonetimServisi.tumDoktorlariGetir());
        if (!model.containsAttribute("yeniDoktor")) {
            model.addAttribute("yeniDoktor", new Doktor());
        }
        return "doktorlar";
    }

    @PostMapping("/doktorlar/ekle")
    public String doktorEkle(@Valid @ModelAttribute("yeniDoktor") Doktor doktor,
                             BindingResult sonuc,
                             Model model,
                             RedirectAttributes yonlendirme) {
        if (sonuc.hasErrors()) {
            model.addAttribute("doktorlar", yonetimServisi.tumDoktorlariGetir());
            return "doktorlar";
        }
        try {
            Doktor kayitli = yonetimServisi.doktorEkle(doktor);
            islemKaydiServisi.kaydet("DOKTOR_EKLE", "Doktor eklendi: " + kayitli.getAdSoyad());
            yonlendirme.addFlashAttribute("basariMesaji", "Doktor başarıyla eklendi.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/doktorlar";
    }

    @PostMapping("/doktorlar/sil/{id}")
    public String doktorSil(@PathVariable Long id, RedirectAttributes yonlendirme) {
        try {
            yonetimServisi.doktorSil(id);
            islemKaydiServisi.kaydet("DOKTOR_SIL", "Doktor silindi. ID: " + id);
            yonlendirme.addFlashAttribute("basariMesaji", "Doktor silindi.");
        } catch (IsKuraliIstisnasi hata) {
            yonlendirme.addFlashAttribute("hataMesaji", hata.getMessage());
        }
        return "redirect:/doktorlar";
    }
}

package com.eczane.servis;

import com.eczane.depo.DoktorRepository;
import com.eczane.depo.HastaRepository;
import com.eczane.depo.KullaniciRepository;
import com.eczane.depo.ReceteRepository;
import com.eczane.depo.SatisRepository;
import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.varlik.Doktor;
import com.eczane.varlik.Hasta;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.Kullanici;
import com.eczane.varlik.Recete;
import com.eczane.varlik.ReceteKalemi;
import com.eczane.varlik.Satis;
import com.eczane.varlik.SatisKalemi;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// خدمة إدارة الوصفات الطبية وعمليات البيع وربطها بتحديث المخزون
@Service
public class SatisVeReceteServisi {

    private final ReceteRepository receteDeposu;
    private final SatisRepository satisDeposu;
    private final HastaRepository hastaDeposu;
    private final DoktorRepository doktorDeposu;
    private final KullaniciRepository kullaniciDeposu;
    private final IlacServisi ilacServisi;

    public SatisVeReceteServisi(ReceteRepository receteDeposu,
                                 SatisRepository satisDeposu,
                                 HastaRepository hastaDeposu,
                                 DoktorRepository doktorDeposu,
                                 KullaniciRepository kullaniciDeposu,
                                 IlacServisi ilacServisi) {
        this.receteDeposu = receteDeposu;
        this.satisDeposu = satisDeposu;
        this.hastaDeposu = hastaDeposu;
        this.doktorDeposu = doktorDeposu;
        this.kullaniciDeposu = kullaniciDeposu;
        this.ilacServisi = ilacServisi;
    }

    // جلب جميع الوصفات الطبية
    @Transactional(readOnly = true)
    public List<Recete> tumReceteleriGetir() {
        return receteDeposu.findAllByOrderByReceteTarihiDesc();
    }

    // إنشاء وصفة طبية جديدة مع بند دواء مرتبط بها
    @Transactional
    public Recete receteOlustur(String receteNo, Long hastaId, Long doktorId, Long ilacId,
                                 int miktar, String kullanimTalimati, String aciklama) {
        if (receteNo == null || receteNo.trim().isEmpty()) {
            throw new IsKuraliIstisnasi("Reçete numarası zorunludur.");
        }
        String temizNo = receteNo.trim();
        if (receteDeposu.existsByReceteNo(temizNo)) {
            throw new IsKuraliIstisnasi("Bu reçete numarası zaten kayıtlı: " + temizNo);
        }
        if (miktar <= 0) {
            throw new IsKuraliIstisnasi("Reçetedeki ilaç miktarı sıfırdan büyük olmalıdır.");
        }

        Hasta hasta = hastaDeposu.findById(hastaId)
                .orElseThrow(() -> new IsKuraliIstisnasi("Seçilen hasta bulunamadı."));
        Doktor doktor = doktorDeposu.findById(doktorId)
                .orElseThrow(() -> new IsKuraliIstisnasi("Seçilen doktor bulunamadı."));
        Ilac ilac = ilacServisi.ilacGetir(ilacId);

        Recete recete = new Recete(temizNo, hasta, doktor, LocalDate.now(), "BEKLIYOR", aciklama);
        ReceteKalemi kalem = new ReceteKalemi(recete, ilac, miktar, kullanimTalimati);
        recete.getKalemler().add(kalem);
        return receteDeposu.save(recete);
    }

    // جلب جميع المبيعات المسجلة
    @Transactional(readOnly = true)
    public List<Satis> tumSatislariGetir() {
        return satisDeposu.findAllByOrderBySatisTarihiDesc();
    }

    // تنفيذ عملية بيع جديدة مع إنقاص المخزون وتسجيل حركة المخزون وحساب المجموع
    @Transactional
    public Satis satisYap(String satisNo, Long ilacId, int miktar, Long hastaId,
                          Long receteId, String kullaniciAdi, String odemeTuru) {
        if (satisNo == null || satisNo.trim().isEmpty()) {
            throw new IsKuraliIstisnasi("Satış numarası zorunludur.");
        }
        String temizSatisNo = satisNo.trim();
        if (satisDeposu.existsBySatisNo(temizSatisNo)) {
            throw new IsKuraliIstisnasi("Bu satış numarası zaten mevcut: " + temizSatisNo);
        }
        if (miktar <= 0) {
            throw new IsKuraliIstisnasi("Satış miktarı sıfırdan büyük olmalıdır.");
        }

        // التحقق من توفر المخزون وإنقاصه عبر خدمة الأدوية
        Ilac ilac = ilacServisi.stokAzalt(ilacId, miktar, "Satış fişi: " + temizSatisNo);

        BigDecimal birimFiyat = ilac.getFiyat();
        BigDecimal toplamTutar = birimFiyat.multiply(BigDecimal.valueOf(miktar));

        Satis satis = new Satis();
        satis.setSatisNo(temizSatisNo);
        satis.setSatisTarihi(LocalDateTime.now());
        satis.setToplamTutar(toplamTutar);
        satis.setOdemeTuru(odemeTuru != null && !odemeTuru.isBlank() ? odemeTuru.trim() : "NAKIT");

        if (hastaId != null) {
            hastaDeposu.findById(hastaId).ifPresent(satis::setHasta);
        }
        if (receteId != null) {
            Recete recete = receteDeposu.findById(receteId)
                    .orElseThrow(() -> new IsKuraliIstisnasi("Seçilen reçete bulunamadı."));
            recete.setDurum("TESLIM_EDILDI");
            receteDeposu.save(recete);
            satis.setRecete(recete);
        }
        if (kullaniciAdi != null && !kullaniciAdi.isBlank()) {
            Kullanici kullanici = kullaniciDeposu.findByKullaniciAdi(kullaniciAdi).orElse(null);
            satis.setKullanici(kullanici);
        }

        SatisKalemi kalem = new SatisKalemi(satis, ilac, miktar, birimFiyat, toplamTutar);
        satis.getKalemler().add(kalem);
        return satisDeposu.save(satis);
    }
}

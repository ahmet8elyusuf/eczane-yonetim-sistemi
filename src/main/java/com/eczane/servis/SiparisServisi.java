package com.eczane.servis;

import com.eczane.depo.SiparisRepository;
import com.eczane.depo.TedarikciRepository;
import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.Siparis;
import com.eczane.varlik.SiparisKalemi;
import com.eczane.varlik.Tedarikci;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// خدمة إدارة طلبات الشراء من الموردين واستلامها لزيادة المخزون
@Service
public class SiparisServisi {

    private final SiparisRepository siparisDeposu;
    private final TedarikciRepository tedarikciDeposu;
    private final IlacServisi ilacServisi;

    public SiparisServisi(SiparisRepository siparisDeposu,
                          TedarikciRepository tedarikciDeposu,
                          IlacServisi ilacServisi) {
        this.siparisDeposu = siparisDeposu;
        this.tedarikciDeposu = tedarikciDeposu;
        this.ilacServisi = ilacServisi;
    }

    // جلب كافة الطلبات مرتبة من الأحدث
    @Transactional(readOnly = true)
    public List<Siparis> tumSiparisleriGetir() {
        return siparisDeposu.findAllByOrderBySiparisTarihiDesc();
    }

    // إنشاء طلب شراء جديد من مورد لدواء محدد
    @Transactional
    public Siparis siparisOlustur(String siparisNo, Long tedarikciId, Long ilacId,
                                  int miktar, BigDecimal birimMaliyet, String aciklama) {
        if (siparisNo == null || siparisNo.trim().isEmpty()) {
            throw new IsKuraliIstisnasi("Sipariş numarası zorunludur.");
        }
        String temizNo = siparisNo.trim();
        if (siparisDeposu.existsBySiparisNo(temizNo)) {
            throw new IsKuraliIstisnasi("Bu sipariş numarası zaten mevcut: " + temizNo);
        }
        if (miktar <= 0) {
            throw new IsKuraliIstisnasi("Sipariş miktarı sıfırdan büyük olmalıdır.");
        }
        if (birimMaliyet == null || birimMaliyet.compareTo(BigDecimal.ZERO) < 0) {
            throw new IsKuraliIstisnasi("Birim maliyet negatif olamaz.");
        }

        Tedarikci tedarikci = tedarikciDeposu.findById(tedarikciId)
                .orElseThrow(() -> new IsKuraliIstisnasi("Seçilen tedarikçi bulunamadı."));
        Ilac ilac = ilacServisi.ilacGetir(ilacId);

        Siparis siparis = new Siparis();
        siparis.setSiparisNo(temizNo);
        siparis.setTedarikci(tedarikci);
        siparis.setSiparisTarihi(LocalDateTime.now());
        siparis.setDurum("BEKLEMEDE");
        siparis.setToplamTutar(birimMaliyet.multiply(BigDecimal.valueOf(miktar)));
        siparis.setAciklama(aciklama);

        SiparisKalemi kalem = new SiparisKalemi(siparis, ilac, miktar, birimMaliyet);
        siparis.getKalemler().add(kalem);
        return siparisDeposu.save(siparis);
    }

    // تأكيد استلام الطلب وزيادة مخزون الأدوية تلقائياً مع منع الاستلام المكرر
    @Transactional
    public Siparis siparisiTeslimAl(Long siparisId) {
        Siparis siparis = siparisDeposu.findById(siparisId)
                .orElseThrow(() -> new IsKuraliIstisnasi("Sipariş bulunamadı. ID: " + siparisId));

        if ("TESLIM_ALINDI".equals(siparis.getDurum())) {
            throw new IsKuraliIstisnasi("Bu sipariş zaten teslim alınmış.");
        }

        for (SiparisKalemi kalem : siparis.getKalemler()) {
            ilacServisi.stokArtir(
                    kalem.getIlac().getId(),
                    kalem.getMiktar(),
                    "Sipariş teslimi: " + siparis.getSiparisNo()
            );
        }

        siparis.setDurum("TESLIM_ALINDI");
        return siparisDeposu.save(siparis);
    }
}

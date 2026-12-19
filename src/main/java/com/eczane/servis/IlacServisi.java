package com.eczane.servis;

import com.eczane.depo.IlacRepository;
import com.eczane.depo.StokHareketRepository;
import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.varlik.HareketTuru;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.StokHareketi;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// طبقة الخدمة التي تدير منطق العمل الخاص بالأدوية وحركات المخزون
@Service
public class IlacServisi {

    public static final int VARSAYILAN_SKT_GUN_SINIRI = 30;

    private final IlacRepository ilacDeposu;
    private final StokHareketRepository stokHareketDeposu;

    public IlacServisi(IlacRepository ilacDeposu, StokHareketRepository stokHareketDeposu) {
        this.ilacDeposu = ilacDeposu;
        this.stokHareketDeposu = stokHareketDeposu;
    }

    // جلب كافة الأدوية المسجلة في النظام
    @Transactional(readOnly = true)
    public List<Ilac> tumIlaclariGetir() {
        return ilacDeposu.findAllByOrderByIlacAdiAsc();
    }

    // جلب دواء محدد بواسطة المعرف
    @Transactional(readOnly = true)
    public Ilac ilacGetir(Long id) {
        if (id == null) {
            throw new IsKuraliIstisnasi("İlaç ID bilgisi boş olamaz.");
        }
        return ilacDeposu.findById(id)
                .orElseThrow(() -> new IsKuraliIstisnasi("İlaç bulunamadı. ID: " + id));
    }

    // إضافة دواء جديد مع التحقق من صحة البيانات وتفرد الباركود
    @Transactional
    public Ilac ilacEkle(Ilac ilac) {
        ilacVerisiniDogrula(ilac);
        String temizBarkod = ilac.getBarkod().trim();
        if (ilacDeposu.existsByBarkod(temizBarkod)) {
            throw new IsKuraliIstisnasi("Bu barkod numarası ile kayıtlı bir ilaç zaten mevcut: " + temizBarkod);
        }
        ilac.setIlacAdi(ilac.getIlacAdi().trim());
        ilac.setBarkod(temizBarkod);
        ilac.setKategori(ilac.getKategori().trim());
        return ilacDeposu.save(ilac);
    }

    // تحديث بيانات دواء موجود مع التحقق من عدم تعارض الباركود
    @Transactional
    public Ilac ilacGuncelle(Long id, Ilac guncelIlac) {
        Ilac mevcutIlac = ilacGetir(id);
        ilacVerisiniDogrula(guncelIlac);
        String temizBarkod = guncelIlac.getBarkod().trim();
        if (ilacDeposu.existsByBarkodAndIdNot(temizBarkod, id)) {
            throw new IsKuraliIstisnasi("Bu barkod başka bir ilaç tarafından kullanılıyor: " + temizBarkod);
        }
        mevcutIlac.setIlacAdi(guncelIlac.getIlacAdi().trim());
        mevcutIlac.setBarkod(temizBarkod);
        mevcutIlac.setKategori(guncelIlac.getKategori().trim());
        mevcutIlac.setStokMiktari(guncelIlac.getStokMiktari());
        mevcutIlac.setMinimumStok(guncelIlac.getMinimumStok());
        mevcutIlac.setSonKullanmaTarihi(guncelIlac.getSonKullanmaTarihi());
        mevcutIlac.setFiyat(guncelIlac.getFiyat());
        return ilacDeposu.save(mevcutIlac);
    }

    // حذف دواء من قاعدة البيانات مع تنظيف حركات المخزون المرتبطة به
    @Transactional
    public void ilacSil(Long id) {
        Ilac ilac = ilacGetir(id);
        stokHareketDeposu.deleteByIlacId(ilac.getId());
        stokHareketDeposu.flush();
        ilacDeposu.delete(ilac);
    }

    // البحث عن الأدوية باستخدام نص البحث
    @Transactional(readOnly = true)
    public List<Ilac> ilacAra(String aramaMetni) {
        if (aramaMetni == null || aramaMetni.trim().isEmpty()) {
            return tumIlaclariGetir();
        }
        return ilacDeposu.ilacAra(aramaMetni.trim());
    }

    // زيادة كمية المخزون وتسجيل حركة إدخال في السجل
    @Transactional
    public Ilac stokArtir(Long ilacId, int miktar, String aciklama) {
        if (miktar <= 0) {
            throw new IsKuraliIstisnasi("Artırılacak stok miktarı sıfırdan büyük olmalıdır.");
        }
        Ilac ilac = ilacGetir(ilacId);
        ilac.setStokMiktari(ilac.getStokMiktari() + miktar);
        Ilac guncellenenIlac = ilacDeposu.save(ilac);

        String hareketAciklamasi = (aciklama == null || aciklama.trim().isEmpty())
                ? "Stok artırımı"
                : aciklama.trim();
        StokHareketi hareket = new StokHareketi(
                guncellenenIlac, HareketTuru.GIRIS, miktar, LocalDateTime.now(), hareketAciklamasi);
        stokHareketDeposu.save(hareket);
        return guncellenenIlac;
    }

    // إنقاص كمية المخزون مع منع الرصيد السالب وتسجيل حركة إخراج
    @Transactional
    public Ilac stokAzalt(Long ilacId, int miktar, String aciklama) {
        if (miktar <= 0) {
            throw new IsKuraliIstisnasi("Azaltılacak stok miktarı sıfırdan büyük olmalıdır.");
        }
        Ilac ilac = ilacGetir(ilacId);
        if (ilac.getStokMiktari() < miktar) {
            throw new IsKuraliIstisnasi(
                    "Yetersiz stok! Mevcut stok: " + ilac.getStokMiktari() + ", talep edilen: " + miktar);
        }
        ilac.setStokMiktari(ilac.getStokMiktari() - miktar);
        Ilac guncellenenIlac = ilacDeposu.save(ilac);

        String hareketAciklamasi = (aciklama == null || aciklama.trim().isEmpty())
                ? "Stok azaltımı"
                : aciklama.trim();
        StokHareketi hareket = new StokHareketi(
                guncellenenIlac, HareketTuru.CIKIS, miktar, LocalDateTime.now(), hareketAciklamasi);
        stokHareketDeposu.save(hareket);
        return guncellenenIlac;
    }

    // جلب قائمة الأدوية ذات المخزون الحرج
    @Transactional(readOnly = true)
    public List<Ilac> kritikStokIlaclariniGetir() {
        return ilacDeposu.kritikStoklariGetir();
    }

    // جلب الأدوية التي اقترب تاريخ انتهاء صلاحيتها خلال عدد أيام معين
    @Transactional(readOnly = true)
    public List<Ilac> sonKullanmaYaklasanIlaclariGetir(int gunSayisi) {
        if (gunSayisi < 0) {
            throw new IsKuraliIstisnasi("Gün sayısı negatif olamaz.");
        }
        LocalDate sinirTarihi = LocalDate.now().plusDays(gunSayisi);
        return ilacDeposu.findBySonKullanmaTarihiLessThanEqualOrderBySonKullanmaTarihiAsc(sinirTarihi);
    }

    // جلب جميع حركات المخزون المسجلة مرتبة من الأحدث
    @Transactional(readOnly = true)
    public List<StokHareketi> tumStokHareketleriniGetir() {
        return stokHareketDeposu.findAllByOrderByIslemTarihiDesc();
    }

    // التحقق من حالة المخزون الحرج لدواء معين
    public boolean kritikStokMu(Ilac ilac) {
        return ilac != null && ilac.kritikStokMu();
    }

    // التحقق من اقتراب انتهاء صلاحية دواء معين
    public boolean sonKullanmaYaklasmisMi(Ilac ilac, int gunSayisi) {
        return ilac != null && ilac.sonKullanmaYaklasmisMi(gunSayisi);
    }

    // دالة داخلية للتحقق من جميع قيود إدخال الدواء
    private void ilacVerisiniDogrula(Ilac ilac) {
        if (ilac == null) {
            throw new IsKuraliIstisnasi("İlaç bilgisi boş olamaz.");
        }
        if (ilac.getIlacAdi() == null || ilac.getIlacAdi().trim().isEmpty()) {
            throw new IsKuraliIstisnasi("İlaç adı boş olamaz.");
        }
        if (ilac.getBarkod() == null || ilac.getBarkod().trim().isEmpty()) {
            throw new IsKuraliIstisnasi("Barkod alanı zorunludur.");
        }
        if (ilac.getKategori() == null || ilac.getKategori().trim().isEmpty()) {
            throw new IsKuraliIstisnasi("Kategori alanı zorunludur.");
        }
        if (ilac.getStokMiktari() == null || ilac.getStokMiktari() < 0) {
            throw new IsKuraliIstisnasi("Stok miktarı negatif olamaz.");
        }
        if (ilac.getMinimumStok() == null || ilac.getMinimumStok() < 0) {
            throw new IsKuraliIstisnasi("Minimum stok negatif olamaz.");
        }
        if (ilac.getSonKullanmaTarihi() == null) {
            throw new IsKuraliIstisnasi("Son kullanma tarihi zorunludur.");
        }
        if (ilac.getFiyat() == null || ilac.getFiyat().compareTo(BigDecimal.ZERO) < 0) {
            throw new IsKuraliIstisnasi("Fiyat negatif olamaz.");
        }
    }
}

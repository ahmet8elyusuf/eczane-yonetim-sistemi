package com.eczane.birim;

import com.eczane.depo.IlacRepository;
import com.eczane.depo.StokHareketRepository;
import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.servis.IlacServisi;
import com.eczane.varlik.Ilac;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// اختبارات الوحدة لإدارة الأدوية (الإضافة، التحديث، الحذف، البحث، والتحقق من القيود)
@Tag("birim")
@ExtendWith(MockitoExtension.class)
class IlacYonetimiBirimTest {

    @Mock
    private IlacRepository ilacDeposu;

    @Mock
    private StokHareketRepository stokHareketDeposu;

    @InjectMocks
    private IlacServisi ilacServisi;

    private Ilac ornekIlac;

    @BeforeEach
    void hazirla() {
        ornekIlac = new Ilac(
                "Parol 500 mg",
                "8699546010011",
                "Ağrı Kesici",
                25,
                10,
                LocalDate.now().plusMonths(6),
                new BigDecimal("65.00")
        );
        ornekIlac.setId(1L);
    }

    // اختبار إضافة دواء جديد بنجاح
    @Test
    @DisplayName("Geçerli bilgilerle ilaç ekleme başarılı olmalıdır")
    void ilacEkleBasarili() {
        when(ilacDeposu.existsByBarkod("8699546010011")).thenReturn(false);
        when(ilacDeposu.save(any(Ilac.class))).thenAnswer(cagri -> cagri.getArgument(0));

        Ilac kaydedilen = ilacServisi.ilacEkle(ornekIlac);

        assertThat(kaydedilen.getIlacAdi()).isEqualTo("Parol 500 mg");
        assertThat(kaydedilen.getBarkod()).isEqualTo("8699546010011");
        verify(ilacDeposu).save(ornekIlac);
    }

    // اختبار منع تكرار رقم الباركود عند الإضافة
    @Test
    @DisplayName("Aynı barkod ile ikinci ilaç eklenmesi engellenmelidir")
    void ilacEkleAyniBarkoduEngeller() {
        when(ilacDeposu.existsByBarkod("8699546010011")).thenReturn(true);

        assertThatThrownBy(() -> ilacServisi.ilacEkle(ornekIlac))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("barkod");

        verify(ilacDeposu, never()).save(any());
    }

    // اختبار تحديث بيانات دواء موجود ومنع تعارض الباركود مع دواء آخر
    @Test
    @DisplayName("İlaç güncelleme mevcut kaydı doğru alanlarla güncellemelidir")
    void ilacGuncelleBasarili() {
        Ilac yeniBilgi = new Ilac(
                "Parol Plus",
                "8699546010011",
                "Ağrı Kesici",
                40,
                12,
                LocalDate.now().plusMonths(12),
                new BigDecimal("85.50")
        );
        when(ilacDeposu.findById(1L)).thenReturn(Optional.of(ornekIlac));
        when(ilacDeposu.existsByBarkodAndIdNot("8699546010011", 1L)).thenReturn(false);
        when(ilacDeposu.save(any(Ilac.class))).thenAnswer(cagri -> cagri.getArgument(0));

        Ilac guncellenen = ilacServisi.ilacGuncelle(1L, yeniBilgi);

        assertThat(guncellenen.getIlacAdi()).isEqualTo("Parol Plus");
        assertThat(guncellenen.getStokMiktari()).isEqualTo(40);
        assertThat(guncellenen.getFiyat()).isEqualByComparingTo("85.50");
    }

    // اختبار منع استخدام باركود دواء آخر أثناء التحديث
    @Test
    @DisplayName("İlaç güncellemede başka ilaca ait barkod engellenmelidir")
    void ilacGuncelleBaskaBarkoduEngeller() {
        when(ilacDeposu.findById(1L)).thenReturn(Optional.of(ornekIlac));
        when(ilacDeposu.existsByBarkodAndIdNot("8699546010011", 1L)).thenReturn(true);

        assertThatThrownBy(() -> ilacServisi.ilacGuncelle(1L, ornekIlac))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("barkod");
    }

    // اختبار حذف دواء موجود
    @Test
    @DisplayName("İlaç silme işlemi mevcut ilacı silmelidir")
    void ilacSilBasarili() {
        when(ilacDeposu.findById(1L)).thenReturn(Optional.of(ornekIlac));

        ilacServisi.ilacSil(1L);

        verify(ilacDeposu).delete(ornekIlac);
    }

    // اختبار البحث عن الأدوية وإرجاع القائمة كاملة عند الفراغ
    @Test
    @DisplayName("İlaç arama metne göre eşleşen kayıtları, boş metinde tümünü döndürmelidir")
    void ilacAraBasarili() {
        when(ilacDeposu.ilacAra("Parol")).thenReturn(List.of(ornekIlac));
        when(ilacDeposu.findAllByOrderByIlacAdiAsc()).thenReturn(List.of(ornekIlac));

        List<Ilac> bulunanlar = ilacServisi.ilacAra("  Parol  ");
        List<Ilac> tumu = ilacServisi.ilacAra("   ");

        assertThat(bulunanlar).hasSize(1);
        assertThat(tumu).hasSize(1);
    }

    // اختبار رفض المدخلات غير الصالحة أو المعرفات غير الموجودة
    @Test
    @DisplayName("Geçersiz veri girişlerinde istisna fırlatılmalıdır")
    void gecersizVeriGirisleriEngellenir() {
        assertThatThrownBy(() -> ilacServisi.ilacEkle(null))
                .isInstanceOf(IsKuraliIstisnasi.class);

        ornekIlac.setIlacAdi("   ");
        assertThatThrownBy(() -> ilacServisi.ilacEkle(ornekIlac))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("İlaç adı");

        ornekIlac.setIlacAdi("Parol");
        ornekIlac.setFiyat(new BigDecimal("-10.00"));
        assertThatThrownBy(() -> ilacServisi.ilacEkle(ornekIlac))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("Fiyat");

        when(ilacDeposu.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> ilacServisi.ilacGetir(999L))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("bulunamadı");
    }
}

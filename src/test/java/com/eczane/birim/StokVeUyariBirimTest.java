package com.eczane.birim;

import com.eczane.depo.IlacRepository;
import com.eczane.depo.StokHareketRepository;
import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.servis.IlacServisi;
import com.eczane.varlik.HareketTuru;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.StokHareketi;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// اختبارات الوحدة لحركات المخزون والتنبيهات الحرجة وانتهاء الصلاحية
@Tag("birim")
@ExtendWith(MockitoExtension.class)
class StokVeUyariBirimTest {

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
                "Augmentin 1000 mg",
                "8699522090123",
                "Antibiyotik",
                25,
                10,
                LocalDate.now().plusMonths(6),
                new BigDecimal("195.00")
        );
        ornekIlac.setId(1L);
    }

    // اختبار زيادة المخزون وتسجيل حركة إدخال
    @Test
    @DisplayName("Stok artırma stok miktarını artırmalı ve GIRIS hareketi kaydetmelidir")
    void stokArtirBasarili() {
        when(ilacDeposu.findById(1L)).thenReturn(Optional.of(ornekIlac));
        when(ilacDeposu.save(any(Ilac.class))).thenAnswer(cagri -> cagri.getArgument(0));

        Ilac sonuc = ilacServisi.stokArtir(1L, 15, "Depo sevkiyatı");

        assertThat(sonuc.getStokMiktari()).isEqualTo(40);
        ArgumentCaptor<StokHareketi> yakalayici = ArgumentCaptor.forClass(StokHareketi.class);
        verify(stokHareketDeposu).save(yakalayici.capture());
        assertThat(yakalayici.getValue().getHareketTuru()).isEqualTo(HareketTuru.GIRIS);
        assertThat(yakalayici.getValue().getMiktar()).isEqualTo(15);
    }

    // اختبار إنقاص المخزون وتسجيل حركة إخراج
    @Test
    @DisplayName("Stok azaltma yeterli stok varsa stoktan düşmeli ve CIKIS hareketi kaydetmelidir")
    void stokAzaltBasarili() {
        when(ilacDeposu.findById(1L)).thenReturn(Optional.of(ornekIlac));
        when(ilacDeposu.save(any(Ilac.class))).thenAnswer(cagri -> cagri.getArgument(0));

        Ilac sonuc = ilacServisi.stokAzalt(1L, 5, "Reçete çıkışı");

        assertThat(sonuc.getStokMiktari()).isEqualTo(20);
        ArgumentCaptor<StokHareketi> yakalayici = ArgumentCaptor.forClass(StokHareketi.class);
        verify(stokHareketDeposu).save(yakalayici.capture());
        assertThat(yakalayici.getValue().getHareketTuru()).isEqualTo(HareketTuru.CIKIS);
        assertThat(yakalayici.getValue().getMiktar()).isEqualTo(5);
    }
    @Test
    // اختبار منع إنقاص المخزون عند عدم كفاية الرصيد

    @DisplayName("Yetersiz stok durumunda stok azaltma engellenmelidir")
    void stokAzaltYetersizStokEngellenir() {
        when(ilacDeposu.findById(1L)).thenReturn(Optional.of(ornekIlac));

        assertThatThrownBy(() -> ilacServisi.stokAzalt(1L, 30, "Fazla satış"))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("Yetersiz stok");

        verify(stokHareketDeposu, never()).save(any());
    }

    // اختبار منع المخزون السالب وكميات الحركة غير الصالحة
    @Test
    @DisplayName("Negatif stok miktarı ile ilaç ekleme ve sıfır/negatif stok hareketi engellenmelidir")
    void negatifStokEngelleme() {
        ornekIlac.setStokMiktari(-3);

        assertThatThrownBy(() -> ilacServisi.ilacEkle(ornekIlac))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("negatif");

        assertThatThrownBy(() -> ilacServisi.stokArtir(1L, 0, "Geçersiz"))
                .isInstanceOf(IsKuraliIstisnasi.class);

        assertThatThrownBy(() -> ilacServisi.stokAzalt(1L, -2, "Geçersiz"))
                .isInstanceOf(IsKuraliIstisnasi.class);
    }

    // اختبار الكشف عن حالة المخزون الحرج
    @Test
    @DisplayName("Kritik stok kontrolü stok minimuma eşit veya altında iken doğru dönmelidir")
    void kritikStokKontrolu() {
        ornekIlac.setStokMiktari(10);
        ornekIlac.setMinimumStok(10);
        assertThat(ilacServisi.kritikStokMu(ornekIlac)).isTrue();

        ornekIlac.setStokMiktari(15);
        assertThat(ilacServisi.kritikStokMu(ornekIlac)).isFalse();
    }

    // اختبار التحقق من اقتراب تاريخ انتهاء الصلاحية
    @Test
    @DisplayName("Son kullanma tarihi kontrolü yaklaşan ve uzak tarihleri ayırt etmelidir")
    void sonKullanmaTarihiKontrolu() {
        ornekIlac.setSonKullanmaTarihi(LocalDate.now().plusDays(10));
        assertThat(ilacServisi.sonKullanmaYaklasmisMi(ornekIlac, 30)).isTrue();

        ornekIlac.setSonKullanmaTarihi(LocalDate.now().plusDays(90));
        assertThat(ilacServisi.sonKullanmaYaklasmisMi(ornekIlac, 30)).isFalse();

        assertThatThrownBy(() -> ilacServisi.sonKullanmaYaklasanIlaclariGetir(-1))
                .isInstanceOf(IsKuraliIstisnasi.class);
    }
}

package com.eczane.birim;

import com.eczane.depo.DoktorRepository;
import com.eczane.depo.HastaRepository;
import com.eczane.depo.KullaniciRepository;
import com.eczane.depo.ReceteRepository;
import com.eczane.depo.SatisRepository;
import com.eczane.depo.SiparisRepository;
import com.eczane.depo.TedarikciRepository;
import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.servis.IlacServisi;
import com.eczane.servis.SatisVeReceteServisi;
import com.eczane.servis.SiparisServisi;
import com.eczane.varlik.Doktor;
import com.eczane.varlik.Hasta;
import com.eczane.varlik.Ilac;
import com.eczane.varlik.Kullanici;
import com.eczane.varlik.Recete;
import com.eczane.varlik.Satis;
import com.eczane.varlik.Siparis;
import com.eczane.varlik.SiparisKalemi;
import com.eczane.varlik.Tedarikci;
import java.math.BigDecimal;
import java.time.LocalDate;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// اختبارات الوحدة لعمليات البيع وطلبات الشراء وقواعد المخزون المرتبطة بها
@Tag("birim")
@ExtendWith(MockitoExtension.class)
class SatisVeSiparisBirimTest {

    @Mock
    private ReceteRepository receteDeposu;
    @Mock
    private SatisRepository satisDeposu;
    @Mock
    private HastaRepository hastaDeposu;
    @Mock
    private DoktorRepository doktorDeposu;
    @Mock
    private KullaniciRepository kullaniciDeposu;
    @Mock
    private SiparisRepository siparisDeposu;
    @Mock
    private TedarikciRepository tedarikciDeposu;
    @Mock
    private IlacServisi ilacServisi;

    @InjectMocks
    private SatisVeReceteServisi satisVeReceteServisi;

    @InjectMocks
    private SiparisServisi siparisServisi;

    private Ilac ornekIlac;
    private Hasta ornekHasta;
    private Tedarikci ornekTedarikci;

    @BeforeEach
    void hazirla() {
        ornekIlac = new Ilac("Parol", "869001", "Ağrı Kesici", 20, 5,
                LocalDate.now().plusMonths(8), new BigDecimal("50.00"));
        ornekIlac.setId(1L);

        ornekHasta = new Hasta("Ayşe Yılmaz", "11111111110", "05320001122", LocalDate.of(1990, 1, 1));
        ornekHasta.setId(10L);

        ornekTedarikci = new Tedarikci("Selçuk Ecza", "02124440001", "info@ecza.example", "İstanbul");
        ornekTedarikci.setId(20L);
    }

    // 1. اختبار إتمام عملية البيع وحساب المجموع وتحديث حالة الوصفة
    @Test
    @DisplayName("1. Geçerli satış stok düşürmeli, tutarı hesaplamalı ve reçeteyi kapatmalıdır")
    void satisYapBasarili() {
        Doktor doktor = new Doktor("Dr. Ali", "Dahiliye", "DIP-1");
        Recete recete = new Recete("REC-1", ornekHasta, doktor, LocalDate.now(), "BEKLIYOR", "");
        recete.setId(5L);

        when(satisDeposu.existsBySatisNo("SAT-1")).thenReturn(false);
        when(ilacServisi.stokAzalt(eq(1L), eq(3), anyString())).thenReturn(ornekIlac);
        when(hastaDeposu.findById(10L)).thenReturn(Optional.of(ornekHasta));
        when(receteDeposu.findById(5L)).thenReturn(Optional.of(recete));
        when(kullaniciDeposu.findByKullaniciAdi("eczaci")).thenReturn(Optional.of(new Kullanici("eczaci", "x", "ECZACI")));
        when(satisDeposu.save(any(Satis.class))).thenAnswer(c -> c.getArgument(0));

        Satis sonuc = satisVeReceteServisi.satisYap("SAT-1", 1L, 3, 10L, 5L, "eczaci", "KART");

        assertThat(sonuc.getToplamTutar()).isEqualByComparingTo("150.00");
        assertThat(recete.getDurum()).isEqualTo("TESLIM_EDILDI");
        verify(ilacServisi).stokAzalt(eq(1L), eq(3), anyString());
    }

    // 2. اختبار منع البيع عند نقص المخزون
    @Test
    @DisplayName("2. Yetersiz stok durumunda satış engellenmelidir")
    void satisYapYetersizStokEngellenir() {
        when(satisDeposu.existsBySatisNo("SAT-2")).thenReturn(false);
        when(ilacServisi.stokAzalt(eq(1L), eq(99), anyString()))
                .thenThrow(new IsKuraliIstisnasi("Yetersiz stok!"));

        assertThatThrownBy(() -> satisVeReceteServisi.satisYap("SAT-2", 1L, 99, null, null, "eczaci", "NAKIT"))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("Yetersiz stok");

        verify(satisDeposu, never()).save(any());
    }

    // 3. اختبار منع تكرار رقم الفاتورة أو إدخال كمية غير صالحة
    @Test
    @DisplayName("3. Tekrarlı satış numarası ve sıfır/negatif satış miktarı engellenmelidir")
    void satisGecersizVeriEngellenir() {
        when(satisDeposu.existsBySatisNo("SAT-MEVCUT")).thenReturn(true);

        assertThatThrownBy(() -> satisVeReceteServisi.satisYap("SAT-MEVCUT", 1L, 2, null, null, "eczaci", "NAKIT"))
                .isInstanceOf(IsKuraliIstisnasi.class);

        when(satisDeposu.existsBySatisNo("SAT-3")).thenReturn(false);
        assertThatThrownBy(() -> satisVeReceteServisi.satisYap("SAT-3", 1L, 0, null, null, "eczaci", "NAKIT"))
                .isInstanceOf(IsKuraliIstisnasi.class);
    }

    // 4. اختبار إنشاء طلب شراء من المورد وحساب التكلفة الإجمالية
    @Test
    @DisplayName("4. Sipariş oluşturma toplam maliyeti hesaplamalı ve BEKLEMEDE kaydetmelidir")
    void siparisOlusturBasarili() {
        when(siparisDeposu.existsBySiparisNo("SIP-1")).thenReturn(false);
        when(tedarikciDeposu.findById(20L)).thenReturn(Optional.of(ornekTedarikci));
        when(ilacServisi.ilacGetir(1L)).thenReturn(ornekIlac);
        when(siparisDeposu.save(any(Siparis.class))).thenAnswer(c -> c.getArgument(0));

        Siparis siparis = siparisServisi.siparisOlustur("SIP-1", 20L, 1L, 10, new BigDecimal("35.00"), "Aylık alım");

        assertThat(siparis.getDurum()).isEqualTo("BEKLEMEDE");
        assertThat(siparis.getToplamTutar()).isEqualByComparingTo("350.00");
        assertThat(siparis.getKalemler()).hasSize(1);
    }

    // 5. اختبار استلام طلب الشراء وزيادة المخزون تلقائياً
    @Test
    @DisplayName("5. Sipariş teslim alma stoğu artırmalı ve durumu TESLIM_ALINDI yapmalıdır")
    void siparisTeslimAlBasarili() {
        Siparis siparis = new Siparis();
        siparis.setId(30L);
        siparis.setSiparisNo("SIP-30");
        siparis.setDurum("BEKLEMEDE");
        siparis.getKalemler().add(new SiparisKalemi(siparis, ornekIlac, 15, new BigDecimal("30.00")));

        when(siparisDeposu.findById(30L)).thenReturn(Optional.of(siparis));
        when(siparisDeposu.save(any(Siparis.class))).thenAnswer(c -> c.getArgument(0));

        Siparis sonuc = siparisServisi.siparisiTeslimAl(30L);

        assertThat(sonuc.getDurum()).isEqualTo("TESLIM_ALINDI");
        verify(ilacServisi).stokArtir(eq(1L), eq(15), anyString());
    }

    // 6. اختبار منع استلام الطلب نفسه مرتين
    @Test
    @DisplayName("6. Zaten teslim alınmış sipariş tekrar teslim alınamamalıdır")
    void siparisCiftTeslimEngellenir() {
        Siparis siparis = new Siparis();
        siparis.setId(31L);
        siparis.setDurum("TESLIM_ALINDI");
        when(siparisDeposu.findById(31L)).thenReturn(Optional.of(siparis));

        assertThatThrownBy(() -> siparisServisi.siparisiTeslimAl(31L))
                .isInstanceOf(IsKuraliIstisnasi.class)
                .hasMessageContaining("zaten teslim");
    }
}

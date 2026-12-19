package com.eczane.varlik;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

// كيان يمثل جدول الأدوية في قاعدة البيانات
@Entity
@Table(name = "ilaclar")
public class Ilac {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // اسم الدواء ولا يمكن أن يكون فارغاً
    @NotBlank(message = "İlaç adı boş olamaz.")
    @Size(max = 150, message = "İlaç adı en fazla 150 karakter olabilir.")
    @Column(name = "ilac_adi", nullable = false, length = 150)
    private String ilacAdi;

    // رقم الباركود ويجب أن يكون فريداً لكل دواء
    @NotBlank(message = "Barkod alanı zorunludur.")
    @Size(max = 64, message = "Barkod en fazla 64 karakter olabilir.")
    @Column(name = "barkod", nullable = false, unique = true, length = 64)
    private String barkod;

    // تصنيف أو فئة الدواء
    @NotBlank(message = "Kategori alanı zorunludur.")
    @Size(max = 100, message = "Kategori en fazla 100 karakter olabilir.")
    @Column(name = "kategori", nullable = false, length = 100)
    private String kategori;

    // كمية المخزون الحالية ولا يمكن أن تكون سالبة
    @NotNull(message = "Stok miktarı zorunludur.")
    @Min(value = 0, message = "Stok miktarı negatif olamaz.")
    @Column(name = "stok_miktari", nullable = false)
    private Integer stokMiktari = 0;

    // الحد الأدنى للمخزون لإطلاق تنبيه النقص الحرج
    @NotNull(message = "Minimum stok alanı zorunludur.")
    @Min(value = 0, message = "Minimum stok negatif olamaz.")
    @Column(name = "minimum_stok", nullable = false)
    private Integer minimumStok = 5;

    // تاريخ انتهاء الصلاحية
    @NotNull(message = "Son kullanma tarihi zorunludur.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "son_kullanma_tarihi", nullable = false)
    private LocalDate sonKullanmaTarihi;

    // سعر الدواء ولا يمكن أن يكون سالباً
    @NotNull(message = "Fiyat alanı zorunludur.")
    @DecimalMin(value = "0.00", inclusive = true, message = "Fiyat negatif olamaz.")
    @Column(name = "fiyat", nullable = false, precision = 12, scale = 2)
    private BigDecimal fiyat;

    // قائمة حركات المخزون المرتبطة بهذا الدواء
    @OneToMany(mappedBy = "ilac", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<StokHareketi> stokHareketleri = new ArrayList<>();

    public Ilac() {
    }

    public Ilac(String ilacAdi, String barkod, String kategori, Integer stokMiktari,
                Integer minimumStok, LocalDate sonKullanmaTarihi, BigDecimal fiyat) {
        this.ilacAdi = ilacAdi;
        this.barkod = barkod;
        this.kategori = kategori;
        this.stokMiktari = stokMiktari;
        this.minimumStok = minimumStok;
        this.sonKullanmaTarihi = sonKullanmaTarihi;
        this.fiyat = fiyat;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIlacAdi() {
        return ilacAdi;
    }

    public void setIlacAdi(String ilacAdi) {
        this.ilacAdi = ilacAdi;
    }

    public String getBarkod() {
        return barkod;
    }

    public void setBarkod(String barkod) {
        this.barkod = barkod;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public Integer getStokMiktari() {
        return stokMiktari;
    }

    public void setStokMiktari(Integer stokMiktari) {
        this.stokMiktari = stokMiktari;
    }

    public Integer getMinimumStok() {
        return minimumStok;
    }

    public void setMinimumStok(Integer minimumStok) {
        this.minimumStok = minimumStok;
    }

    public LocalDate getSonKullanmaTarihi() {
        return sonKullanmaTarihi;
    }

    public void setSonKullanmaTarihi(LocalDate sonKullanmaTarihi) {
        this.sonKullanmaTarihi = sonKullanmaTarihi;
    }

    public BigDecimal getFiyat() {
        return fiyat;
    }

    public void setFiyat(BigDecimal fiyat) {
        this.fiyat = fiyat;
    }

    public List<StokHareketi> getStokHareketleri() {
        return stokHareketleri;
    }

    public void setStokHareketleri(List<StokHareketi> stokHareketleri) {
        this.stokHareketleri = stokHareketleri;
    }

    // دالة تتحقق مما إذا كان المخزون في المستوى الحرج
    public boolean kritikStokMu() {
        return stokMiktari != null && minimumStok != null && stokMiktari <= minimumStok;
    }

    // دالة تتحقق مما إذا اقترب تاريخ انتهاء الصلاحية خلال عدد أيام محدد
    public boolean sonKullanmaYaklasmisMi(int gunSiniri) {
        if (sonKullanmaTarihi == null) {
            return false;
        }
        LocalDate bugun = LocalDate.now();
        return !sonKullanmaTarihi.isAfter(bugun.plusDays(gunSiniri));
    }

    // دالة تتحقق مما إذا كان تاريخ الصلاحية قد انتهى بالفعل
    public boolean sonKullanmaGecmisMi() {
        return sonKullanmaTarihi != null && sonKullanmaTarihi.isBefore(LocalDate.now());
    }
}

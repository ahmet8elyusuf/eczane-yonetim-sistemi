package com.eczane.varlik;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

// كيان يمثل جدول حركات المخزون المرتبط بالأدوية
@Entity
@Table(name = "stok_hareketleri")
public class StokHareketi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // الدواء المرتبط بهذه الحركة
    @NotNull(message = "İlaç seçimi zorunludur.")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ilac_id", nullable = false)
    private Ilac ilac;

    // نوع الحركة (إدخال أو إخراج)
    @NotNull(message = "Hareket türü zorunludur.")
    @Enumerated(EnumType.STRING)
    @Column(name = "hareket_turu", nullable = false, length = 30)
    private HareketTuru hareketTuru;

    // الكمية المتغيرة ويجب أن تكون أكبر من الصفر
    @NotNull(message = "Miktar zorunludur.")
    @Min(value = 1, message = "Miktar en az 1 olmalıdır.")
    @Column(name = "miktar", nullable = false)
    private Integer miktar;

    // تاريخ ووقت تنفيذ الحركة
    @NotNull
    @Column(name = "islem_tarihi", nullable = false)
    private LocalDateTime islemTarihi = LocalDateTime.now();

    // وصف توضيحي للحركة
    @Size(max = 255, message = "Açıklama en fazla 255 karakter olabilir.")
    @Column(name = "aciklama", length = 255)
    private String aciklama;

    public StokHareketi() {
    }

    public StokHareketi(Ilac ilac, HareketTuru hareketTuru, Integer miktar, LocalDateTime islemTarihi, String aciklama) {
        this.ilac = ilac;
        this.hareketTuru = hareketTuru;
        this.miktar = miktar;
        this.islemTarihi = islemTarihi;
        this.aciklama = aciklama;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Ilac getIlac() {
        return ilac;
    }

    public void setIlac(Ilac ilac) {
        this.ilac = ilac;
    }

    public HareketTuru getHareketTuru() {
        return hareketTuru;
    }

    public void setHareketTuru(HareketTuru hareketTuru) {
        this.hareketTuru = hareketTuru;
    }

    public Integer getMiktar() {
        return miktar;
    }

    public void setMiktar(Integer miktar) {
        this.miktar = miktar;
    }

    public LocalDateTime getIslemTarihi() {
        return islemTarihi;
    }

    public void setIslemTarihi(LocalDateTime islemTarihi) {
        this.islemTarihi = islemTarihi;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}

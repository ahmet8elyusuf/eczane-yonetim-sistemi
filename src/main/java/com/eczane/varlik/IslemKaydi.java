package com.eczane.varlik;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

// كيان يمثل جدول سجل العمليات والتدقيق الإداري في النظام
@Entity
@Table(name = "islem_kayitlari")
public class IslemKaydi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "kullanici_adi", nullable = false, length = 80)
    private String kullaniciAdi;

    @NotBlank
    @Column(name = "islem_turu", nullable = false, length = 60)
    private String islemTuru;

    @NotBlank
    @Column(name = "detay", nullable = false, length = 300)
    private String detay;

    @NotNull
    @Column(name = "islem_tarihi", nullable = false)
    private LocalDateTime islemTarihi = LocalDateTime.now();

    public IslemKaydi() {
    }

    public IslemKaydi(String kullaniciAdi, String islemTuru, String detay) {
        this.kullaniciAdi = kullaniciAdi;
        this.islemTuru = islemTuru;
        this.detay = detay;
        this.islemTarihi = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getIslemTuru() {
        return islemTuru;
    }

    public void setIslemTuru(String islemTuru) {
        this.islemTuru = islemTuru;
    }

    public String getDetay() {
        return detay;
    }

    public void setDetay(String detay) {
        this.detay = detay;
    }

    public LocalDateTime getIslemTarihi() {
        return islemTarihi;
    }

    public void setIslemTarihi(LocalDateTime islemTarihi) {
        this.islemTarihi = islemTarihi;
    }
}

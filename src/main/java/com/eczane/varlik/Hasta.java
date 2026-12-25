package com.eczane.varlik;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

// كيان يمثل جدول المرضى المسجلين في الصيدلية
@Entity
@Table(name = "hastalar")
public class Hasta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // الاسم الكامل للمريض
    @NotBlank(message = "Ad soyad alanı boş olamaz.")
    @Size(max = 120)
    @Column(name = "ad_soyad", nullable = false, length = 120)
    private String adSoyad;

    // رقم الهوية الوطنية الفريد المكون من 11 خانة
    @NotBlank(message = "TC Kimlik No zorunludur.")
    @Size(min = 11, max = 11, message = "TC Kimlik No 11 haneli olmalıdır.")
    @Column(name = "tc_no", nullable = false, unique = true, length = 11)
    private String tcNo;

    // رقم هاتف المريض
    @NotBlank(message = "Telefon alanı zorunludur.")
    @Size(max = 30)
    @Column(name = "telefon", nullable = false, length = 30)
    private String telefon;

    // تاريخ ميلاد المريض
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "dogum_tarihi")
    private LocalDate dogumTarihi;

    public Hasta() {
    }

    public Hasta(String adSoyad, String tcNo, String telefon, LocalDate dogumTarihi) {
        this.adSoyad = adSoyad;
        this.tcNo = tcNo;
        this.telefon = telefon;
        this.dogumTarihi = dogumTarihi;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyad;
    }

    public String getTcNo() {
        return tcNo;
    }

    public void setTcNo(String tcNo) {
        this.tcNo = tcNo;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public LocalDate getDogumTarihi() {
        return dogumTarihi;
    }

    public void setDogumTarihi(LocalDate dogumTarihi) {
        this.dogumTarihi = dogumTarihi;
    }
}

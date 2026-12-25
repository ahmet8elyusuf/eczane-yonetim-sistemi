package com.eczane.varlik;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// كيان يمثل جدول الأطباء المصدرين للوصفات الطبية
@Entity
@Table(name = "doktorlar")
public class Doktor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // اسم الطبيب الكامل
    @NotBlank(message = "Doktor adı boş olamaz.")
    @Size(max = 120)
    @Column(name = "ad_soyad", nullable = false, length = 120)
    private String adSoyad;

    // التخصص الطبي
    @NotBlank(message = "Uzmanlık alanı zorunludur.")
    @Size(max = 100)
    @Column(name = "uzmanlik", nullable = false, length = 100)
    private String uzmanlik;

    // رقم الشهادة الطبية الفريد
    @NotBlank(message = "Diploma no zorunludur.")
    @Size(max = 50)
    @Column(name = "diploma_no", nullable = false, unique = true, length = 50)
    private String diplomaNo;

    public Doktor() {
    }

    public Doktor(String adSoyad, String uzmanlik, String diplomaNo) {
        this.adSoyad = adSoyad;
        this.uzmanlik = uzmanlik;
        this.diplomaNo = diplomaNo;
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

    public String getUzmanlik() {
        return uzmanlik;
    }

    public void setUzmanlik(String uzmanlik) {
        this.uzmanlik = uzmanlik;
    }

    public String getDiplomaNo() {
        return diplomaNo;
    }

    public void setDiplomaNo(String diplomaNo) {
        this.diplomaNo = diplomaNo;
    }
}

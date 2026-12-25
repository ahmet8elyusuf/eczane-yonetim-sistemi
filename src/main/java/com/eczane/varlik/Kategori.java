package com.eczane.varlik;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// كيان يمثل جدول تصنيفات الأدوية في الصيدلية
@Entity
@Table(name = "kategoriler")
public class Kategori {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // اسم التصنيف الفريد
    @NotBlank(message = "Kategori adı boş olamaz.")
    @Size(max = 100, message = "Kategori adı en fazla 100 karakter olabilir.")
    @Column(name = "kategori_adi", nullable = false, unique = true, length = 100)
    private String kategoriAdi;

    // وصف التصنيف
    @Size(max = 255, message = "Açıklama en fazla 255 karakter olabilir.")
    @Column(name = "aciklama", length = 255)
    private String aciklama;

    public Kategori() {
    }

    public Kategori(String kategoriAdi, String aciklama) {
        this.kategoriAdi = kategoriAdi;
        this.aciklama = aciklama;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getKategoriAdi() {
        return kategoriAdi;
    }

    public void setKategoriAdi(String kategoriAdi) {
        this.kategoriAdi = kategoriAdi;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}

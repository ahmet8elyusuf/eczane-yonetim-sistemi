package com.eczane.varlik;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// كيان يمثل جدول الموردين ومستودعات الأدوية
@Entity
@Table(name = "tedarikciler")
public class Tedarikci {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // اسم المورد الفريد
    @NotBlank(message = "Tedarikçi adı boş olamaz.")
    @Size(max = 150)
    @Column(name = "tedarikci_adi", nullable = false, unique = true, length = 150)
    private String tedarikciAdi;

    // رقم هاتف المورد
    @NotBlank(message = "Telefon alanı zorunludur.")
    @Size(max = 30)
    @Column(name = "telefon", nullable = false, length = 30)
    private String telefon;

    // البريد الإلكتروني للمورد
    @Size(max = 120)
    @Column(name = "eposta", length = 120)
    private String eposta;

    // عنوان المورد
    @Size(max = 255)
    @Column(name = "adres", length = 255)
    private String adres;

    public Tedarikci() {
    }

    public Tedarikci(String tedarikciAdi, String telefon, String eposta, String adres) {
        this.tedarikciAdi = tedarikciAdi;
        this.telefon = telefon;
        this.eposta = eposta;
        this.adres = adres;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTedarikciAdi() {
        return tedarikciAdi;
    }

    public void setTedarikciAdi(String tedarikciAdi) {
        this.tedarikciAdi = tedarikciAdi;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getEposta() {
        return eposta;
    }

    public void setEposta(String eposta) {
        this.eposta = eposta;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }
}

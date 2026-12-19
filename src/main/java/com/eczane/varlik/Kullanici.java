package com.eczane.varlik;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

// كيان يمثل جدول المستخدمين لإدارة تسجيل الدخول والصلاحيات
@Entity
@Table(name = "kullanicilar")
public class Kullanici {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // اسم المستخدم الفريد
    @NotBlank(message = "Kullanıcı adı zorunludur.")
    @Column(name = "kullanici_adi", nullable = false, unique = true, length = 80)
    private String kullaniciAdi;

    // كلمة المرور المشفرة باستخدام BCrypt
    @NotBlank(message = "Şifre zorunludur.")
    @Column(name = "sifre", nullable = false, length = 255)
    private String sifre;

    // دور المستخدم في النظام
    @NotBlank(message = "Rol alanı zorunludur.")
    @Column(name = "rol", nullable = false, length = 40)
    private String rol;

    public Kullanici() {
    }

    public Kullanici(String kullaniciAdi, String sifre, String rol) {
        this.kullaniciAdi = kullaniciAdi;
        this.sifre = sifre;
        this.rol = rol;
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

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}

package com.eczane.varlik;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// كيان يمثل جدول الأدوار في النظام لتنظيم صلاحيات المستخدمين
@Entity
@Table(name = "roller")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // اسم الدور الفريد مثل ADMIN أو ECZACI أو PERSONEL
    @NotBlank(message = "Rol adı zorunludur.")
    @Size(max = 40, message = "Rol adı en fazla 40 karakter olabilir.")
    @Column(name = "rol_adi", nullable = false, unique = true, length = 40)
    private String rolAdi;

    // وصف توضيحي لمهام هذا الدور
    @Size(max = 255, message = "Açıklama en fazla 255 karakter olabilir.")
    @Column(name = "aciklama", length = 255)
    private String aciklama;

    public Rol() {
    }

    public Rol(String rolAdi, String aciklama) {
        this.rolAdi = rolAdi;
        this.aciklama = aciklama;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRolAdi() {
        return rolAdi;
    }

    public void setRolAdi(String rolAdi) {
        this.rolAdi = rolAdi;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}

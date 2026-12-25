package com.eczane.varlik;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

// كيان يمثل بند الدواء المطلوب ضمن طلب الشراء
@Entity
@Table(name = "siparis_kalemleri")
public class SiparisKalemi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "siparis_id", nullable = false)
    private Siparis siparis;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ilac_id", nullable = false)
    private Ilac ilac;

    @NotNull
    @Min(value = 1)
    @Column(name = "miktar", nullable = false)
    private Integer miktar;

    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "birim_maliyet", nullable = false, precision = 12, scale = 2)
    private BigDecimal birimMaliyet;

    public SiparisKalemi() {
    }

    public SiparisKalemi(Siparis siparis, Ilac ilac, Integer miktar, BigDecimal birimMaliyet) {
        this.siparis = siparis;
        this.ilac = ilac;
        this.miktar = miktar;
        this.birimMaliyet = birimMaliyet;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Siparis getSiparis() {
        return siparis;
    }

    public void setSiparis(Siparis siparis) {
        this.siparis = siparis;
    }

    public Ilac getIlac() {
        return ilac;
    }

    public void setIlac(Ilac ilac) {
        this.ilac = ilac;
    }

    public Integer getMiktar() {
        return miktar;
    }

    public void setMiktar(Integer miktar) {
        this.miktar = miktar;
    }

    public BigDecimal getBirimMaliyet() {
        return birimMaliyet;
    }

    public void setBirimMaliyet(BigDecimal birimMaliyet) {
        this.birimMaliyet = birimMaliyet;
    }
}

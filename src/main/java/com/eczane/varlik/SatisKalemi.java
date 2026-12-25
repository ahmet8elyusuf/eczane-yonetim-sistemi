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

// كيان يمثل بند الدواء المباع داخل فاتورة المبيعات
@Entity
@Table(name = "satis_kalemleri")
public class SatisKalemi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "satis_id", nullable = false)
    private Satis satis;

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
    @Column(name = "birim_fiyat", nullable = false, precision = 12, scale = 2)
    private BigDecimal birimFiyat;

    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "ara_toplam", nullable = false, precision = 12, scale = 2)
    private BigDecimal araToplam;

    public SatisKalemi() {
    }

    public SatisKalemi(Satis satis, Ilac ilac, Integer miktar, BigDecimal birimFiyat, BigDecimal araToplam) {
        this.satis = satis;
        this.ilac = ilac;
        this.miktar = miktar;
        this.birimFiyat = birimFiyat;
        this.araToplam = araToplam;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Satis getSatis() {
        return satis;
    }

    public void setSatis(Satis satis) {
        this.satis = satis;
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

    public BigDecimal getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(BigDecimal birimFiyat) {
        this.birimFiyat = birimFiyat;
    }

    public BigDecimal getAraToplam() {
        return araToplam;
    }

    public void setAraToplam(BigDecimal araToplam) {
        this.araToplam = araToplam;
    }
}

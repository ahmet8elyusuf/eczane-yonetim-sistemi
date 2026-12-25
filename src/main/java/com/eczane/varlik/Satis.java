package com.eczane.varlik;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// كيان يمثل جدول فواتير المبيعات في الصيدلية
@Entity
@Table(name = "satislar")
public class Satis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Satış numarası zorunludur.")
    @Column(name = "satis_no", nullable = false, unique = true, length = 50)
    private String satisNo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hasta_id")
    private Hasta hasta;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "recete_id")
    private Recete recete;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "kullanici_id")
    private Kullanici kullanici;

    @NotNull
    @Column(name = "satis_tarihi", nullable = false)
    private LocalDateTime satisTarihi = LocalDateTime.now();

    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "toplam_tutar", nullable = false, precision = 12, scale = 2)
    private BigDecimal toplamTutar = BigDecimal.ZERO;

    @NotBlank
    @Column(name = "odeme_turu", nullable = false, length = 30)
    private String odemeTuru = "NAKIT";

    @OneToMany(mappedBy = "satis", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<SatisKalemi> kalemler = new ArrayList<>();

    public Satis() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSatisNo() {
        return satisNo;
    }

    public void setSatisNo(String satisNo) {
        this.satisNo = satisNo;
    }

    public Hasta getHasta() {
        return hasta;
    }

    public void setHasta(Hasta hasta) {
        this.hasta = hasta;
    }

    public Recete getRecete() {
        return recete;
    }

    public void setRecete(Recete recete) {
        this.recete = recete;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public LocalDateTime getSatisTarihi() {
        return satisTarihi;
    }

    public void setSatisTarihi(LocalDateTime satisTarihi) {
        this.satisTarihi = satisTarihi;
    }

    public BigDecimal getToplamTutar() {
        return toplamTutar;
    }

    public void setToplamTutar(BigDecimal toplamTutar) {
        this.toplamTutar = toplamTutar;
    }

    public String getOdemeTuru() {
        return odemeTuru;
    }

    public void setOdemeTuru(String odemeTuru) {
        this.odemeTuru = odemeTuru;
    }

    public List<SatisKalemi> getKalemler() {
        return kalemler;
    }

    public void setKalemler(List<SatisKalemi> kalemler) {
        this.kalemler = kalemler;
    }
}

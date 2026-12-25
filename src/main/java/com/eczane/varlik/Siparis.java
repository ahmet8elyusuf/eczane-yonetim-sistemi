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

// كيان يمثل جدول طلبات الشراء من الموردين
@Entity
@Table(name = "siparisler")
public class Siparis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Sipariş numarası zorunludur.")
    @Column(name = "siparis_no", nullable = false, unique = true, length = 50)
    private String siparisNo;

    @NotNull(message = "Tedarikçi seçimi zorunludur.")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "tedarikci_id", nullable = false)
    private Tedarikci tedarikci;

    @NotNull
    @Column(name = "siparis_tarihi", nullable = false)
    private LocalDateTime siparisTarihi = LocalDateTime.now();

    @NotBlank
    @Column(name = "durum", nullable = false, length = 30)
    private String durum = "BEKLEMEDE";

    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "toplam_tutar", nullable = false, precision = 12, scale = 2)
    private BigDecimal toplamTutar = BigDecimal.ZERO;

    @Column(name = "aciklama", length = 255)
    private String aciklama;

    @OneToMany(mappedBy = "siparis", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<SiparisKalemi> kalemler = new ArrayList<>();

    public Siparis() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSiparisNo() {
        return siparisNo;
    }

    public void setSiparisNo(String siparisNo) {
        this.siparisNo = siparisNo;
    }

    public Tedarikci getTedarikci() {
        return tedarikci;
    }

    public void setTedarikci(Tedarikci tedarikci) {
        this.tedarikci = tedarikci;
    }

    public LocalDateTime getSiparisTarihi() {
        return siparisTarihi;
    }

    public void setSiparisTarihi(LocalDateTime siparisTarihi) {
        this.siparisTarihi = siparisTarihi;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public BigDecimal getToplamTutar() {
        return toplamTutar;
    }

    public void setToplamTutar(BigDecimal toplamTutar) {
        this.toplamTutar = toplamTutar;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public List<SiparisKalemi> getKalemler() {
        return kalemler;
    }

    public void setKalemler(List<SiparisKalemi> kalemler) {
        this.kalemler = kalemler;
    }
}

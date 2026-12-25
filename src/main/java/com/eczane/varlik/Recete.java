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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

// كيان يمثل جدول الوصفات الطبية المرتبطة بالمريض والطبيب
@Entity
@Table(name = "receteler")
public class Recete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // رقم الوصفة الفريد
    @NotBlank(message = "Reçete no zorunludur.")
    @Column(name = "recete_no", nullable = false, unique = true, length = 50)
    private String receteNo;

    // المريض صاحب الوصفة
    @NotNull(message = "Hasta seçimi zorunludur.")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "hasta_id", nullable = false)
    private Hasta hasta;

    // الطبيب المصدر للوصفة
    @NotNull(message = "Doktor seçimi zorunludur.")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "doktor_id", nullable = false)
    private Doktor doktor;

    // تاريخ كتابة الوصفة
    @NotNull(message = "Reçete tarihi zorunludur.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "recete_tarihi", nullable = false)
    private LocalDate receteTarihi = LocalDate.now();

    // حالة الوصفة (قيد الانتظار أو مصروفة)
    @NotBlank
    @Column(name = "durum", nullable = false, length = 30)
    private String durum = "BEKLIYOR";

    // ملاحظات إضافية على الوصفة
    @Column(name = "aciklama", length = 255)
    private String aciklama;

    // بنود الأدوية المسجلة ضمن الوصفة
    @OneToMany(mappedBy = "recete", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ReceteKalemi> kalemler = new ArrayList<>();

    public Recete() {
    }

    public Recete(String receteNo, Hasta hasta, Doktor doktor, LocalDate receteTarihi, String durum, String aciklama) {
        this.receteNo = receteNo;
        this.hasta = hasta;
        this.doktor = doktor;
        this.receteTarihi = receteTarihi;
        this.durum = durum;
        this.aciklama = aciklama;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReceteNo() {
        return receteNo;
    }

    public void setReceteNo(String receteNo) {
        this.receteNo = receteNo;
    }

    public Hasta getHasta() {
        return hasta;
    }

    public void setHasta(Hasta hasta) {
        this.hasta = hasta;
    }

    public Doktor getDoktor() {
        return doktor;
    }

    public void setDoktor(Doktor doktor) {
        this.doktor = doktor;
    }

    public LocalDate getReceteTarihi() {
        return receteTarihi;
    }

    public void setReceteTarihi(LocalDate receteTarihi) {
        this.receteTarihi = receteTarihi;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public List<ReceteKalemi> getKalemler() {
        return kalemler;
    }

    public void setKalemler(List<ReceteKalemi> kalemler) {
        this.kalemler = kalemler;
    }
}

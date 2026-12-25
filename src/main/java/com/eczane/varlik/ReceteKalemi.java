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
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// كيان يمثل بند الدواء الموصوف داخل الوصفة الطبية
@Entity
@Table(name = "recete_kalemleri")
public class ReceteKalemi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recete_id", nullable = false)
    private Recete recete;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ilac_id", nullable = false)
    private Ilac ilac;

    @NotNull
    @Min(value = 1, message = "Miktar en az 1 olmalıdır.")
    @Column(name = "miktar", nullable = false)
    private Integer miktar;

    @Column(name = "kullanim_talimati", length = 200)
    private String kullanimTalimati;

    public ReceteKalemi() {
    }

    public ReceteKalemi(Recete recete, Ilac ilac, Integer miktar, String kullanimTalimati) {
        this.recete = recete;
        this.ilac = ilac;
        this.miktar = miktar;
        this.kullanimTalimati = kullanimTalimati;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Recete getRecete() {
        return recete;
    }

    public void setRecete(Recete recete) {
        this.recete = recete;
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

    public String getKullanimTalimati() {
        return kullanimTalimati;
    }

    public void setKullanimTalimati(String kullanimTalimati) {
        this.kullanimTalimati = kullanimTalimati;
    }
}

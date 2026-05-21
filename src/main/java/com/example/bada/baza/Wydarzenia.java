package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "WYDARZENIA")
public class Wydarzenia {
    @Id
    @Column(name = "ID_WYDARZENIA", nullable = false)
    private Long id;

    @Column(name = "PLAN_WYDARZENIA", length = 200)
    private String planWydarzenia;

    @Column(name = "DATA_WYDARZENIA")
    private LocalDate dataWydarzenia;

    @Column(name = "CENA_WEJSCIA")
    private Long cenaWejscia;

    public Long getCenaWejscia() {
        return cenaWejscia;
    }

    public void setCenaWejscia(Long cenaWejscia) {
        this.cenaWejscia = cenaWejscia;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "PLACOWKI_ID_PLACOWKI", nullable = false)
    private Placowki placowkiIdPlacowki;

    @OneToMany(mappedBy = "wydarzeniaIdWydarzenia", fetch = FetchType.EAGER)
    private List<PrzestrzenWydarzeniowa> przestrzenWydarzeniowa;

    @OneToMany(mappedBy = "wydarzeniaIdWydarzenia", fetch = FetchType.EAGER)
    private List<Organizatorzy> organizatorzy;

    // Gettery i settery
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlanWydarzenia() {
        return planWydarzenia;
    }

    public void setPlanWydarzenia(String planWydarzenia) {
        this.planWydarzenia = planWydarzenia;
    }

    public LocalDate getDataWydarzenia() {
        return dataWydarzenia;
    }

    public void setDataWydarzenia(LocalDate dataWydarzenia) {
        this.dataWydarzenia = dataWydarzenia;
    }

    public Placowki getPlacowkiIdPlacowki() {
        return placowkiIdPlacowki;
    }

    public void setPlacowkiIdPlacowki(Placowki placowkiIdPlacowki) {
        this.placowkiIdPlacowki = placowkiIdPlacowki;
    }

    public List<PrzestrzenWydarzeniowa> getPrzestrzenWydarzeniowa() {
        return przestrzenWydarzeniowa;
    }

    public void setPrzestrzenWydarzeniowa(List<PrzestrzenWydarzeniowa> przestrzenWydarzeniowa) {
        this.przestrzenWydarzeniowa = przestrzenWydarzeniowa;
    }

    public List<Organizatorzy> getOrganizatorzy() {
        return organizatorzy;
    }

    public void setOrganizatorzy(List<Organizatorzy> organizatorzy) {
        this.organizatorzy = organizatorzy;
    }

}
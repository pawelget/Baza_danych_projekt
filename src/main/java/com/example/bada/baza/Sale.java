package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "SALE")
public class Sale {
    @Id
    @Column(name = "ID_SALI", nullable = false)
    private Long id;

    @Column(name = "NUMER_SALI", nullable = false)
    private Long numerSali;

    @Column(name = "POJEMNOSC")
    private Long pojemnosc;

    @Column(name = "PROJEKTOR")
    private Long projektor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "PLACOWKI_ID_PLACOWKI", nullable = false)
    private Placowki placowkiIdPlacowki;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getNumerSali() {
        return numerSali;
    }

    public void setNumerSali(Long numerSali) {
        this.numerSali = numerSali;
    }

    public Long getPojemnosc() {
        return pojemnosc;
    }

    public void setPojemnosc(Long pojemnosc) {
        this.pojemnosc = pojemnosc;
    }

    public Long getProjektor() {
        return projektor;
    }

    public void setProjektor(Long projektor) {
        this.projektor = projektor;
    }

    public Placowki getPlacowkiIdPlacowki() {
        return placowkiIdPlacowki;
    }

    public void setPlacowkiIdPlacowki(Placowki placowkiIdPlacowki) {
        this.placowkiIdPlacowki = placowkiIdPlacowki;
    }

}
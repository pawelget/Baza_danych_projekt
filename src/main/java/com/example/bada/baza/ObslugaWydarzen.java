package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "OBSLUGA_WYDARZEN")
public class ObslugaWydarzen {
    @Id
    @Column(name = "ID_OBSLUGI", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "PRACOWNICY_ID_PRACOWNIKA", nullable = false)
    private Pracownicy pracownicyIdPracownika;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "WYDARZENIA_ID_WYDARZENIA", nullable = false)
    private Wydarzenia wydarzeniaIdWydarzenia;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pracownicy getPracownicyIdPracownika() {
        return pracownicyIdPracownika;
    }

    public void setPracownicyIdPracownika(Pracownicy pracownicyIdPracownika) {
        this.pracownicyIdPracownika = pracownicyIdPracownika;
    }

    public Wydarzenia getWydarzeniaIdWydarzenia() {
        return wydarzeniaIdWydarzenia;
    }

    public void setWydarzeniaIdWydarzenia(Wydarzenia wydarzeniaIdWydarzenia) {
        this.wydarzeniaIdWydarzenia = wydarzeniaIdWydarzenia;
    }

}
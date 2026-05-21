package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "PRACOWNICY")
public class Pracownicy {
    @Id
    @Column(name = "ID_PRACOWNIKA", nullable = false)
    private Long id;

    @Column(name = "PESEL", length = 11)
    private String pesel;

    @Column(name = "IMIE", nullable = false, length = 20)
    private String imie;

    @Column(name = "NAZWISKO", nullable = false, length = 30)
    private String nazwisko;

    @Column(name = "PLEC", length = 1)
    private String plec;

    @Column(name = "NUMER_TELEFONU", nullable = false, length = 12)
    private String numerTelefonu;

    @Column(name = "EMAIL", length = 50)
    private String email;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "ADRESY_ID_ADRESU", nullable = false)
    private Adresy adresyIdAdresu;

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

    public String getPesel() {
        return pesel;
    }

    public void setPesel(String pesel) {
        this.pesel = pesel;
    }

    public String getImie() {
        return imie;
    }

    public void setImie(String imie) {
        this.imie = imie;
    }

    public String getNazwisko() {
        return nazwisko;
    }

    public void setNazwisko(String nazwisko) {
        this.nazwisko = nazwisko;
    }

    public String getPlec() {
        return plec;
    }

    public void setPlec(String plec) {
        this.plec = plec;
    }

    public String getNumerTelefonu() {
        return numerTelefonu;
    }

    public void setNumerTelefonu(String numerTelefonu) {
        this.numerTelefonu = numerTelefonu;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Adresy getAdresyIdAdresu() {
        return adresyIdAdresu;
    }

    public void setAdresyIdAdresu(Adresy adresyIdAdresu) {
        this.adresyIdAdresu = adresyIdAdresu;
    }

    public Placowki getPlacowkiIdPlacowki() {
        return placowkiIdPlacowki;
    }

    public void setPlacowkiIdPlacowki(Placowki placowkiIdPlacowki) {
        this.placowkiIdPlacowki = placowkiIdPlacowki;
    }

}
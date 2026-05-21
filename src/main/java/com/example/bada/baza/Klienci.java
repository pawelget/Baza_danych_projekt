package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "KLIENCI")
public class Klienci {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "klienci_seq")
    @SequenceGenerator(
            name = "klienci_seq",
            sequenceName = "KLIENCI_SEQ",
            allocationSize = 1
    )
    @Column(name = "ID_KLIENTA", nullable = false)
    private Long id;

    @Column(name = "IMIE", nullable = false, length = 20)
    private String imie;

    @Column(name = "NAZWISKO", nullable = false, length = 30)
    private String nazwisko;

    @Column(name = "NUMER_TELEFONU", nullable = false, length = 12)
    private String numerTelefonu;

    @Column(name = "EMAIL", length = 50)
    private String email;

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

    public Placowki getPlacowkiIdPlacowki() {
        return placowkiIdPlacowki;
    }

    public void setPlacowkiIdPlacowki(Placowki placowkiIdPlacowki) {
        this.placowkiIdPlacowki = placowkiIdPlacowki;
    }

}
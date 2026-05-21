package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Entity
@Table(name = "PLACOWKI")
public class Placowki {
    @Id
    @Column(name = "ID_PLACOWKI", nullable = false)
    private Long id;

    @Column(name = "NAZWA", nullable = false, length = 30)
    private String nazwa;

    @Column(name = "DATA_ZALOZENIA")
    private LocalDate dataZalozenia;

    @Column(name = "NUMER_TELEFONU", nullable = false, length = 12)
    private String numerTelefonu;

    @Column(name = "EMAIL", length = 30)
    private String email;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "ADRESY_ID_ADRESU", nullable = false)
    private Adresy adresyIdAdresu;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNazwa() {
        return nazwa;
    }

    public void setNazwa(String nazwa) {
        this.nazwa = nazwa;
    }

    public LocalDate getDataZalozenia() {
        return dataZalozenia;
    }

    public void setDataZalozenia(LocalDate dataZalozenia) {
        this.dataZalozenia = dataZalozenia;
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

}
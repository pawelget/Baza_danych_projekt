package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "ORGANIZATORZY")
public class Organizatorzy {
    @Id
    @Column(name = "ID_ORGANIZATORA", nullable = false)
    private Long id;

    @Column(name = "NAZWA_ORGANIZATORA", nullable = false, length = 20)
    private String nazwaOrganizatora;

    @Column(name = "NUMER_TELEFONU", nullable = false, length = 12)
    private String numerTelefonu;

    @Column(name = "EMAIL", length = 50)
    private String email;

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

    public String getNazwaOrganizatora() {
        return nazwaOrganizatora;
    }

    public void setNazwaOrganizatora(String nazwaOrganizatora) {
        this.nazwaOrganizatora = nazwaOrganizatora;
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

    public Wydarzenia getWydarzeniaIdWydarzenia() {
        return wydarzeniaIdWydarzenia;
    }

    public void setWydarzeniaIdWydarzenia(Wydarzenia wydarzeniaIdWydarzenia) {
        this.wydarzeniaIdWydarzenia = wydarzeniaIdWydarzenia;
    }

}
package com.example.bada.baza;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "STANOWISKA")
public class Stanowiska {
    @Id
    @Column(name = "ID_STANOWISKA", nullable = false)
    private Long id;

    @Column(name = "NAZWA", nullable = false, length = 20)
    private String nazwa;

    @Column(name = "OPIS", length = 500)
    private String opis;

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

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

}
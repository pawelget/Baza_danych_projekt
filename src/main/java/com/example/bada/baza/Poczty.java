package com.example.bada.baza;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "POCZTY")
public class Poczty {
    @Id
    @Column(name = "ID_POCZTY", nullable = false)
    private Long id;

    @Column(name = "KOD_POCZTOWY", length = 6)
    private String kodPocztowy;

    @Column(name = "NAZWA_POCZTY", length = 30)
    private String nazwaPoczty;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getKodPocztowy() {
        return kodPocztowy;
    }

    public void setKodPocztowy(String kodPocztowy) {
        this.kodPocztowy = kodPocztowy;
    }

    public String getNazwaPoczty() {
        return nazwaPoczty;
    }

    public void setNazwaPoczty(String nazwaPoczty) {
        this.nazwaPoczty = nazwaPoczty;
    }

}
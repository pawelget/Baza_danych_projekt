package com.example.bada.baza;

import jakarta.persistence.*;

@Entity
@Table(name = "UZYTKOWNICY")
public class Uzytkownik {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "uzytkownicy_seq")
    @SequenceGenerator(
            name = "uzytkownicy_seq",
            sequenceName = "UZYTKOWNICY_SEQ",
            allocationSize = 1
    )
    @Column(name = "ID_UZYTKOWNIKA", nullable = false)
    private Long id;

    // login – użyjemy emaila
    @Column(name = "EMAIL", nullable = false, unique = true, length = 50)
    private String email;

    @Column(name = "HASLO", nullable = false, length = 100)
    private String haslo;

    // np. ROLE_KLIENT
    @Column(name = "ROLA", nullable = false, length = 30)
    private String rola;

    // powiązanie z tabelą KLIENCI (1:1)
    @OneToOne
    @JoinColumn(name = "KLIENT_ID")
    private Klienci klient;

    // gettery i settery
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getHaslo() {
        return haslo;
    }

    public void setHaslo(String haslo) {
        this.haslo = haslo;
    }

    public String getRola() {
        return rola;
    }

    public void setRola(String rola) {
        this.rola = rola;
    }

    public Klienci getKlient() {
        return klient;
    }

    public void setKlient(Klienci klient) {
        this.klient = klient;
    }
}

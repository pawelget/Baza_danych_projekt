package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Table(name = "ORGANIZACJA_ZAJEC")
public class OrganizacjaZajec {
    @Id
    @Column(name = "ID_ORGANIZACJI", nullable = false)
    private Long id;

    @Column(name = "GODZINA_ROZPOCZECIA", nullable = false)
    private LocalDateTime godzinaRozpoczecia;

    @Column(name = "GODZINA_ZAKONCZENIA", nullable = false)
    private LocalDateTime godzinaZakonczenia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "PRACOWNICY_ID_PRACOWNIKA", nullable = false)
    private Pracownicy pracownicyIdPracownika;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "ZAJECIA_ID_ZAJEC", nullable = false)
    private Zajecia zajeciaIdZajec;

    // Gettery i settery
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getGodzinaRozpoczecia() {
        return godzinaRozpoczecia;
    }

    public void setGodzinaRozpoczecia(LocalDateTime godzinaRozpoczecia) {
        this.godzinaRozpoczecia = godzinaRozpoczecia;
    }

    public LocalDateTime getGodzinaZakonczenia() {
        return godzinaZakonczenia;
    }

    public void setGodzinaZakonczenia(LocalDateTime godzinaZakonczenia) {
        this.godzinaZakonczenia = godzinaZakonczenia;
    }

    public Pracownicy getPracownicyIdPracownika() {
        return pracownicyIdPracownika;
    }

    public void setPracownicyIdPracownika(Pracownicy pracownicyIdPracownika) {
        this.pracownicyIdPracownika = pracownicyIdPracownika;
    }

    public Zajecia getZajeciaIdZajec() {
        return zajeciaIdZajec;
    }

    public void setZajeciaIdZajec(Zajecia zajeciaIdZajec) {
        this.zajeciaIdZajec = zajeciaIdZajec;
    }
}
package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Entity
@Table(name = "ZATRUDNIENIA")
public class Zatrudnienia {
    @Id
    @Column(name = "ID_ZATRUDNIENIA", nullable = false)
    private Long id;

    @Column(name = "DATA_ZATRUDNIENIA", nullable = false)
    private LocalDate dataZatrudnienia;

    @Column(name = "DATA_ZWOLNIENIA")
    private LocalDate dataZwolnienia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "PRACOWNICY_ID_PRACOWNIKA", nullable = false)
    private Pracownicy pracownicyIdPracownika;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "STANOWISKA_ID_STANOWISKA", nullable = false)
    private Stanowiska stanowiskaIdStanowiska;

    @Column(name = "WYNAGRODZENIE", nullable = false)
    private Long wynagrodzenie;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDataZatrudnienia() {
        return dataZatrudnienia;
    }

    public void setDataZatrudnienia(LocalDate dataZatrudnienia) {
        this.dataZatrudnienia = dataZatrudnienia;
    }

    public LocalDate getDataZwolnienia() {
        return dataZwolnienia;
    }

    public void setDataZwolnienia(LocalDate dataZwolnienia) {
        this.dataZwolnienia = dataZwolnienia;
    }

    public Pracownicy getPracownicyIdPracownika() {
        return pracownicyIdPracownika;
    }

    public void setPracownicyIdPracownika(Pracownicy pracownicyIdPracownika) {
        this.pracownicyIdPracownika = pracownicyIdPracownika;
    }

    public Stanowiska getStanowiskaIdStanowiska() {
        return stanowiskaIdStanowiska;
    }

    public void setStanowiskaIdStanowiska(Stanowiska stanowiskaIdStanowiska) {
        this.stanowiskaIdStanowiska = stanowiskaIdStanowiska;
    }

    public Long getWynagrodzenie() {
        return wynagrodzenie;
    }

    public void setWynagrodzenie(Long wynagrodzenie) {
        this.wynagrodzenie = wynagrodzenie;
    }

}
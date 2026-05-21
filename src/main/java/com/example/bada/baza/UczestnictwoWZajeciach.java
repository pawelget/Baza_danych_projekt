package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "UCZESTNICTWO_W_ZAJECIACH")
public class UczestnictwoWZajeciach {
    @EmbeddedId
    private UczestnictwoWZajeciachId id;

    @MapsId("klienciIdKlienta")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "KLIENCI_ID_KLIENTA", nullable = false)
    private Klienci klienciIdKlienta;

    @MapsId("zajeciaIdZajec")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "ZAJECIA_ID_ZAJEC", nullable = false)
    private Zajecia zajeciaIdZajec;

    public UczestnictwoWZajeciachId getId() {
        return id;
    }

    public void setId(UczestnictwoWZajeciachId id) {
        this.id = id;
    }

    public Klienci getKlienciIdKlienta() {
        return klienciIdKlienta;
    }

    public void setKlienciIdKlienta(Klienci klienciIdKlienta) {
        this.klienciIdKlienta = klienciIdKlienta;
    }

    public Zajecia getZajeciaIdZajec() {
        return zajeciaIdZajec;
    }

    public void setZajeciaIdZajec(Zajecia zajeciaIdZajec) {
        this.zajeciaIdZajec = zajeciaIdZajec;
    }

}
package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "UCZESTNICTWO_W_WYDARZENIACH")
public class UczestnictwoWWydarzeniach {
    @EmbeddedId
    private UczestnictwoWWydarzeniachId id;

    @MapsId("wydarzeniaIdWydarzenia")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "WYDARZENIA_ID_WYDARZENIA", nullable = false)
    private Wydarzenia wydarzeniaIdWydarzenia;

    @MapsId("klienciIdKlienta")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "KLIENCI_ID_KLIENTA", nullable = false)
    private Klienci klienciIdKlienta;

    public UczestnictwoWWydarzeniachId getId() {
        return id;
    }

    public void setId(UczestnictwoWWydarzeniachId id) {
        this.id = id;
    }

    public Wydarzenia getWydarzeniaIdWydarzenia() {
        return wydarzeniaIdWydarzenia;
    }

    public void setWydarzeniaIdWydarzenia(Wydarzenia wydarzeniaIdWydarzenia) {
        this.wydarzeniaIdWydarzenia = wydarzeniaIdWydarzenia;
    }

    public Klienci getKlienciIdKlienta() {
        return klienciIdKlienta;
    }

    public void setKlienciIdKlienta(Klienci klienciIdKlienta) {
        this.klienciIdKlienta = klienciIdKlienta;
    }
}